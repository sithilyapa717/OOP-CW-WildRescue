package wildrescue.model;

// Bird animal
public class Bird extends Animal {
    private final boolean canFly;

    public Bird(boolean canFly) {
        super(AnimalCategory.BIRD);
        this.canFly = canFly;
    }

    @Override
    public int getHandlingRisk() {
        if (canFly) {
            return 3;
        }
        return 1;
    }

    @Override
    public String getTraitName() {
        return "can fly";
    }

    @Override
    public boolean getTraitValue() {
        return canFly;
    }
}
