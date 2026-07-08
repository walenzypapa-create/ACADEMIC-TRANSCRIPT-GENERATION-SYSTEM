package transcriptsystem.exceptions;

/** Thrown when user-supplied data fails validation rules. */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
