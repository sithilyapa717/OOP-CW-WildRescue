package wildrescue.model;

// Rescue skills
public enum RescueSkill {
    FIRST_AID("First aid"),
    CLIMBING("Climbing"),
    WATER_RESCUE("Water rescue"),
    CONFINED_SPACE("Confined space"),
    VENOMOUS_HANDLING("Venomous handling");

    private final String displayName;

    RescueSkill(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
