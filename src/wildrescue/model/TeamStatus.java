package wildrescue.model;

/**
 * Team statuses.
 *
 * @author Y A Sithil Nethsuka Yapa (RGU 2609816)
 */
public enum TeamStatus {
    AVAILABLE("Available"),
    ASSIGNED("Assigned"),
    UNAVAILABLE("Unavailable");

    private final String displayName;

    TeamStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
