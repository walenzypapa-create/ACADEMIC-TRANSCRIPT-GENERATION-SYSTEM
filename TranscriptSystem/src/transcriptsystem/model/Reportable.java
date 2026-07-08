package transcriptsystem.model;

/**
 * Contract for any entity capable of producing a printable transcript/report.
 * Demonstrates ABSTRACTION — the service and GUI layers depend only on this
 * contract, never on Student's internal representation.
 */
public interface Reportable {
    String generateReport();
}
