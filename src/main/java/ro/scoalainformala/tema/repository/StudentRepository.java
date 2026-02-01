package ro.scoalainformala.tema.repository;

import ro.scoalainformala.tema.model.OrderBy;
import ro.scoalainformala.tema.model.Student;

import java.util.List;

public interface StudentRepository {
    void addStudent(Student student);

    void deleteStudentById(String idCnp);

    List<Student> retrieveAllStudentsWithAge(String ageInput);

    List<Student> listStudentsOrderedBy(OrderBy orderBy);
}