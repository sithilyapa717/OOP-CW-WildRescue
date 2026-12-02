package wildrescue.model;

/**
 * Location types.
 *
 * @author Y A Sithil Nethsuka Yapa (RGU 2609816)
 */
public enum LocationType {
    ROAD("Road"),
    WATER("Water"),
    ROOFTOP("Rooftop"),
    TREE("Tree"),
    DRAIN("Drain"),
    GARDEN("Garden");

    private final String displayName;

    LocationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
