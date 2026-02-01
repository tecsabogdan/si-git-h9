package ro.scoalainformala.tema.exceptions;

public class StudentRepositoryException extends RuntimeException {
    public StudentRepositoryException(String message) {
        super(message);
    }
}