package ro.scoalainformala.tema.exceptions;

public class StudentValidationException extends RuntimeException {
    public StudentValidationException(String message) {
        super(message);
    }
}