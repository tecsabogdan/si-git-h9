package ro.scoalainformala.tema.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.scoalainformala.tema.model.OrderBy;
import ro.scoalainformala.tema.exceptions.StudentNotFoundException;
import ro.scoalainformala.tema.exceptions.StudentRepositoryException;
import ro.scoalainformala.tema.exceptions.StudentValidationException;
import ro.scoalainformala.tema.model.Student;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudentMemoryRepositoryTest {

    private StudentRepository repo;

    @BeforeEach
    void setUp() {
        repo = new StudentMemoryRepository(Path.of("logs", "student-repo-test.log"));
    }

    @Test
    void createStudent_invalidCnp_nonDigitsOrWrongLength() {
        assertThrows(StudentValidationException.class, () ->
                Student.of("Ana", "Popescu", LocalDate.of(2000, 1, 1), "F", "123"));

        assertThrows(StudentValidationException.class, () ->
                Student.of("Ana", "Popescu", LocalDate.of(2000, 1, 1), "F", "123456789012a"));

        assertThrows(StudentValidationException.class, () ->
                Student.of("Ana", "Popescu", LocalDate.of(2000, 1, 1), "F", "12345678901234"));
    }

    @Test
    void addStudent_duplicateId() {
        Student s1 = Student.of("Ana", "Ionescu", LocalDate.of(2000, 5, 10), "F", "1234567890123");
        Student s2 = Student.of("Mihai", "Popescu", LocalDate.of(1999, 12, 1), "M", "1234567890123");

        repo.addStudent(s1);
        assertThrows(StudentRepositoryException.class, () -> repo.addStudent(s2));
    }

    @Test
    void deleteStudent_emptyId() {
        assertThrows(StudentRepositoryException.class, () -> repo.deleteStudentById("   "));
    }

    @Test
    void deleteStudent_notExisting() {
        assertThrows(StudentNotFoundException.class, () -> repo.deleteStudentById("1234567890123"));
    }

    @Test
    void retrieveAllStudentsWithAge_ageNotNumber() {
        assertThrows(StudentRepositoryException.class, () -> repo.retrieveAllStudentsWithAge("abc"));
    }

    @Test
    void retrieveAllStudentsWithAge_negative() {
        assertThrows(StudentRepositoryException.class, () -> repo.retrieveAllStudentsWithAge("-1"));
    }

    @Test
    void listOrdered_nullEnum() {
        assertThrows(StudentRepositoryException.class, () -> repo.listStudentsOrderedBy(null));
    }

    @Test
    void listOrdered_byLastName_enum() {
        repo.addStudent(Student.of("Ana", "Zamfir", LocalDate.of(2000, 5, 10), "F", "1111111111111"));
        repo.addStudent(Student.of("Mihai", "Andrei", LocalDate.of(1999, 12, 1), "M", "2222222222222"));
        repo.addStudent(Student.of("Ioana", "Popescu", LocalDate.of(2002, 3, 20), "F", "3333333333333"));

        List<Student> ordered = repo.listStudentsOrderedBy(OrderBy.LAST_NAME);

        assertEquals("Andrei", ordered.get(0).getLastName());
        assertEquals("Popescu", ordered.get(1).getLastName());
        assertEquals("Zamfir", ordered.get(2).getLastName());
    }

    @Test
    void listOrdered_byBirthDate_enum() {
        repo.addStudent(Student.of("Ana", "Ionescu", LocalDate.of(2001, 1, 1), "F", "1111111111111"));
        repo.addStudent(Student.of("Mihai", "Popescu", LocalDate.of(1998, 1, 1), "M", "2222222222222"));
        repo.addStudent(Student.of("Ioana", "Andrei", LocalDate.of(2000, 1, 1), "F", "3333333333333"));

        List<Student> ordered = repo.listStudentsOrderedBy(OrderBy.BIRTH_DATE);

        assertEquals(LocalDate.of(1998, 1, 1), ordered.get(0).getDateOfBirth());
        assertEquals(LocalDate.of(2000, 1, 1), ordered.get(1).getDateOfBirth());
        assertEquals(LocalDate.of(2001, 1, 1), ordered.get(2).getDateOfBirth());
    }
}