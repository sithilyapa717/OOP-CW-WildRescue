package wildrescue.model;

// Mammal animal
public class Mammal extends Animal {
    private final boolean large;

    public Mammal(boolean large) {
        super(AnimalCategory.MAMMAL);
        this.large = large;
    }

    @Override
    public int getHandlingRisk() {
        if (large) {
            return 6;
        }
        return 2;
    }

    @Override
    public String getTraitName() {
        return "large";
    }

    @Override
    public boolean getTraitValue() {
        return large;
    }
}
