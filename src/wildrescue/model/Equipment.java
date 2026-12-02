package wildrescue.model;

// Rescue equipment
public enum Equipment {
    ANIMAL_CARRIER("Animal carrier"),
    CLIMBING_GEAR("Climbing gear"),
    LADDER("Ladder"),
    NET("Net"),
    SNAKE_HOOK("Snake hook"),
    BOAT("Boat"),
    FIRST_AID_KIT("First aid kit");

    private final String displayName;

    Equipment(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
