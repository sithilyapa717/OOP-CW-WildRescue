package wildrescue.model;

/**
 * Incident statuses.
 *
 * @author Y A Sithil Nethsuka Yapa (RGU 2609816)
 */
public enum IncidentStatus {
    REPORTED("Reported"),
    PENDING_ASSIGNMENT("Pending Assignment"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String displayName;

    IncidentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
