package wildrescue.model;

import wildrescue.exception.InvalidAnimalTypeException;

// Abstract animal
public abstract class Animal {
    private final AnimalCategory category;

    protected Animal(AnimalCategory category) {
        this.category = category;
    }

    public AnimalCategory getCategory() {
        return category;
    }

    public abstract int getHandlingRisk();

    public abstract String getTraitName();

    public abstract boolean getTraitValue();

    public String describe() {
        return category.getDisplayName() + " (" + getTraitName() + ": " + getTraitValue() + ")";
    }

    public static AnimalCategory parseCategory(String text) throws InvalidAnimalTypeException {
        if (text == null) {
            throw new InvalidAnimalTypeException("Animal type is missing.");
        }
        String wanted = text.trim().toUpperCase();
        AnimalCategory[] all = AnimalCategory.values();
        for (int i = 0; i < all.length; i++) {
            if (all[i].name().equals(wanted)) {
                return all[i];
            }
        }
        throw new InvalidAnimalTypeException("Invalid animal type: '" + text
                + "'. Allowed: BIRD, REPTILE, MAMMAL.");
    }

    public static Animal create(AnimalCategory category, boolean trait) {
        switch (category) {
            case BIRD:
                return new Bird(trait);
            case REPTILE:
                return new Reptile(trait);
            default:
                return new Mammal(trait);
        }
    }
}
