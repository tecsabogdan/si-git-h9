package ro.scoalainformala.tema.repository;

import ro.scoalainformala.tema.model.OrderBy;
import ro.scoalainformala.tema.exceptions.StudentNotFoundException;
import ro.scoalainformala.tema.exceptions.StudentRepositoryException;
import ro.scoalainformala.tema.config.LogConfig;
import ro.scoalainformala.tema.model.Student;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.ArrayList;;
import java.util.List;
import java.util.Map;


public class StudentMemoryRepository implements StudentRepository {

    private static Logger log = Logger.getLogger(StudentMemoryRepository.class.getName());
    private final Map<String, Student> byId = new LinkedHashMap<>();

    public StudentMemoryRepository() {

        this(Path.of("logs", "student-repo.log"));
    }

    public StudentMemoryRepository(Path logFile) {
        this.log = LogConfig.createFileLogger(StudentMemoryRepository.class.getName(), logFile);
    }

    @Override
    public void addStudent(Student student) {
        Objects.requireNonNull(student, "student must not be null");

        String id = safeTrim(student.getIdCnp());
        if (id.isEmpty()) throw new StudentRepositoryException("ID (CNP) must not be empty.");

        if (byId.containsKey(id)) {
            log.warning("Attempt to add duplicate student id=" + id);
            throw new StudentRepositoryException("Student with ID already exists: " + id);
        }

        byId.put(id, student);
        log.info("Student added id=" + id);
    }

    @Override
    public void deleteStudentById(String idCnp) {
        String id = safeTrim(idCnp);
        if (id.isEmpty()) throw new StudentRepositoryException("ID is empty.");

        Student removed = byId.remove(id);
        if (removed == null) {
            log.warning("Delete failed, student not found id=" + id);
            throw new StudentNotFoundException("Student does not exist for ID: " + id);
        }

        log.info("Student deleted id=" + id);
    }

    @Override
    public List<Student> retrieveAllStudentsWithAge(String ageInput) {
        String a = safeTrim(ageInput);
        if (a.isEmpty()) throw new StudentRepositoryException("Age input is empty.");

        final int age;
        try {
            age = Integer.parseInt(a);
        } catch (NumberFormatException e) {
            log.log(Level.WARNING, "Age is not a number: " + ageInput, e);
            throw new StudentRepositoryException("Age is not a number: " + ageInput);
        }
        if (age < 0) throw new StudentRepositoryException("Age is negative: " + age);

        List<Student> result = new ArrayList<>();
        for (Student s : byId.values()) {
            if (s.getAge() == age) result.add(s);
        }
        log.info("Retrieve all students with age = " + age + " -> " + result.size() + " students");
        return List.copyOf(result);
    }

    @Override
    public List<Student> listStudentsOrderedBy(OrderBy orderBy) {
        if (orderBy == null) throw new StudentRepositoryException("OrderBy input is null.");

        Comparator<Student> comparator = switch (orderBy) {
            case LAST_NAME -> Comparator
                    .comparing(Student::getLastName, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Student::getFirstName, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Student::getIdCnp);
            case BIRTH_DATE -> Comparator
                    .comparing(Student::getDateOfBirth)
                    .thenComparing(Student::getLastName, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Student::getIdCnp);
        };

        List<Student> list = new ArrayList<>(byId.values());
        list.sort(comparator);

        log.info("List students ordered by = " + orderBy + " -> " + list.size() + " students");
        return List.copyOf(list);
    }

    private static String safeTrim(String s) {

        return s == null ? "" : s.trim();
    }
}
