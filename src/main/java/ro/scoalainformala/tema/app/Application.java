package ro.scoalainformala.tema.app;


import ro.scoalainformala.tema.model.OrderBy;
import ro.scoalainformala.tema.model.Student;
import ro.scoalainformala.tema.repository.StudentMemoryRepository;
import ro.scoalainformala.tema.repository.StudentRepository;

import java.time.LocalDate;

public class Application {
    public static void main(String[] args) {

        StudentRepository repo = new StudentMemoryRepository();

        repo.addStudent(Student.of("Marcel", "Oprisan", LocalDate.of(2000, 5, 10), "F", "1234567890123"));
        repo.addStudent(Student.of("Iorga", "Rusu", LocalDate.of(1999, 12, 1), "male", "2234567890123"));
        repo.addStudent(Student.of("Anastasia", "Mateescu", LocalDate.of(2001, 3, 20), "f", "3234567890123"));

        System.out.println("=== ORDER BY LAST NAME ===");
        repo.listStudentsOrderedBy(OrderBy.LAST_NAME).forEach(System.out::println);

        System.out.println("\n=== ORDER BY BIRTH DATE ===");
        repo.listStudentsOrderedBy(OrderBy.BIRTH_DATE).forEach(System.out::println);

        int age = Student.of("Tmp", "Tmp", LocalDate.of(2000, 1, 1), "M", "4234567890123").getAge();
        System.out.println("\n=== STUDENTS WITH AGE " + age + " ===");
        repo.retrieveAllStudentsWithAge(String.valueOf(age)).forEach(System.out::println);

        repo.deleteStudentById("2234567890123");
        System.out.println("\nDeleted student with id 2234567890123");
    }

}