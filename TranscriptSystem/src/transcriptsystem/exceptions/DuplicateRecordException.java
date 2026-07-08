package transcriptsystem.exceptions;

/** Thrown when attempting to register a student ID or course code that already exists. */
public class DuplicateRecordException extends Exception {
    public DuplicateRecordException(String message) {
        super(message);
    }
}
