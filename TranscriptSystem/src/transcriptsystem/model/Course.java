package transcriptsystem.model;

import transcriptsystem.exceptions.InvalidInputException;

import java.io.Serializable;

/**
 * Represents an entry in the course catalog.
 * Demonstrates ENCAPSULATION — credit hours are validated on assignment.
 */
public class Course implements Serializable {

    private String code;
    private String title;
    private int creditHours;

    public Course(String code, String title, int creditHours) throws InvalidInputException {
        setCode(code);
        setTitle(title);
        setCreditHours(creditHours);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) throws InvalidInputException {
        if (code == null || code.trim().isEmpty()) {
            throw new InvalidInputException("Course code cannot be empty.");
        }
        this.code = code.trim().toUpperCase();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) throws InvalidInputException {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidInputException("Course title cannot be empty.");
        }
        this.title = title.trim();
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) throws InvalidInputException {
        if (creditHours < 1 || creditHours > 6) {
            throw new InvalidInputException("Credit hours must be between 1 and 6.");
        }
        this.creditHours = creditHours;
    }

    @Override
    public String toString() {
        return code + " - " + title + " (" + creditHours + " credits)";
    }
}
