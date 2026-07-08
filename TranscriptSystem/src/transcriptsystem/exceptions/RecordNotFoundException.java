package transcriptsystem.exceptions;

/** Thrown when a lookup for a given student ID or course code finds no match. */
public class RecordNotFoundException extends Exception {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
