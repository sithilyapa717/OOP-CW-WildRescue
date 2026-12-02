package wildrescue.model;

// Reptile animal
public class Reptile extends Animal {
    private final boolean venomous;

    public Reptile(boolean venomous) {
        super(AnimalCategory.REPTILE);
        this.venomous = venomous;
    }

    @Override
    public int getHandlingRisk() {
        if (venomous) {
            return 10;
        }
        return 3;
    }

    @Override
    public String getTraitName() {
        return "venomous";
    }

    @Override
    public boolean getTraitValue() {
        return venomous;
    }
}
