package ro.scoalainformala.tema.model;

import ro.scoalainformala.tema.exceptions.StudentValidationException;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.Locale;

public final class Student {

    private final String firstName;
    private final String lastName;
    private final LocalDate dateOfBirth;
    private final String idCnp;

    private Student(String firstName, String lastName, LocalDate dateOfBirth, Gender gender, String idCnp) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.idCnp = idCnp;
    }

    public static Student of(String firstName,
                             String lastName,
                             LocalDate dateOfBirth,
                             String genderInput,
                             String idCnp) {

        String fn = safeTrim(firstName);
        String ln = safeTrim(lastName);
        String id = safeTrim(idCnp);

        if (fn.isEmpty()) throw new StudentValidationException("First name must not be empty.");
        if (ln.isEmpty()) throw new StudentValidationException("Last name must not be empty.");

        validateCnp(id);
        Gender g = parseGender(genderInput);
        validateBirthDate(dateOfBirth);

        return new Student(fn, ln, dateOfBirth, g, id);
    }

    private static void validateBirthDate(LocalDate dob) {
        if (dob == null) throw new StudentValidationException("Date of birth must not be null.");

        int year = dob.getYear();
        int minYear = 1900;
        LocalDate today = LocalDate.now();
        int maxYear = today.getYear() - 18;

        if (year < minYear || year > maxYear) {
            throw new StudentValidationException(
                    "Date of birth must be between year " + minYear + " and " + maxYear + " (must be at least 18).");
        }
        if (dob.isAfter(today)) {
            throw new StudentValidationException("Date of birth cannot be in the future.");
        }
    }

    private static void validateCnp(String cnp) {
        if (cnp.isEmpty()) throw new StudentValidationException("ID (CNP) must not be empty.");
        if (!cnp.matches("\\d{13}")) {
            throw new StudentValidationException("ID (CNP) must contain exactly 13 digits.");
        }
    }

    private static Gender parseGender(String genderInput) {
        String g = safeTrim(genderInput).toUpperCase(Locale.ROOT);
        if (g.isEmpty()) throw new StudentValidationException("Gender must not be empty.");

        return switch (g) {
            case "M", "MALE" -> Gender.MALE;
            case "F", "FEMALE" -> Gender.FEMALE;
            default -> throw new StudentValidationException("Gender must be M/F or Male/Female.");
        };
    }

    private static String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    public int getAge() {

        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public String getFirstName() {

        return firstName;
    }

    public String getLastName() {

        return lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getIdCnp() {

        return idCnp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student other)) return false;
        return idCnp.equals(other.idCnp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCnp);
    }

    @Override
    public String toString() {
        return "Student{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", idCnp='" + idCnp + '\'' +
                '}';
    }
}