package wildrescue.model;

/**
 * Animal categories.
 *
 * @author Y A Sithil Nethsuka Yapa (RGU 2609816)
 */
public enum AnimalCategory {
    BIRD("Bird"),
    REPTILE("Reptile"),
    MAMMAL("Mammal");

    private final String displayName;

    AnimalCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
