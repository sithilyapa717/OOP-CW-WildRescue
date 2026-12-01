package wildrescue.model;

/**
 * Animal conditions.
 *
 * @author Y A Sithil Nethsuka Yapa (RGU 2609816)
 */
public enum Condition {
    INJURED("Injured"),
    TRAPPED("Trapped"),
    DISPLACED("Displaced"),
    ABANDONED("Abandoned");

    private final String displayName;

    Condition(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
