package transcriptsystem.model;

import transcriptsystem.exceptions.InvalidInputException;

import java.io.Serializable;

/**
 * Abstract superclass for any person in the system.
 * Demonstrates ABSTRACTION (abstract class + abstract method) and
 * ENCAPSULATION (private fields exposed only through validating
 * getters/setters).
 */
public abstract class Person implements Serializable {

    private String id;
    private String firstName;
    private String lastName;
    private String email;

    public Person(String id, String firstName, String lastName, String email) throws InvalidInputException {
        setId(id);
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) throws InvalidInputException {
        if (id == null || id.trim().isEmpty()) {
            throw new InvalidInputException("ID cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) throws InvalidInputException {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new InvalidInputException("First name cannot be empty.");
        }
        this.firstName = firstName.trim();
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) throws InvalidInputException {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new InvalidInputException("Last name cannot be empty.");
        }
        this.lastName = lastName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws InvalidInputException {
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
            throw new InvalidInputException("Email format is invalid: " + email);
        }
        this.email = email.trim();
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** Abstract hook overridden differently by each subclass — enables POLYMORPHISM. */
    public abstract String getRole();

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", id, getFullName(), getRole());
    }
}
