package transcriptsystem.exceptions;

/** Thrown when a transcript is requested for a student with no recorded grades. */
public class InsufficientDataException extends Exception {
    public InsufficientDataException(String message) {
        super(message);
    }
}
