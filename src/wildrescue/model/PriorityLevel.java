package wildrescue.model;

/**
 * Priority levels.
 *
 * @author Y A Sithil Nethsuka Yapa (RGU 2609816)
 */
public enum PriorityLevel {
    CRITICAL("Critical"),
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    private final String displayName;

    PriorityLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
