package pepse.world.trees.fruits;

/**
 * Decorator representing a large fruit: multiplies size by 1.5 and adds +10 bonus energy.
 */
public class LargeFruitDecorator extends FruitDecorator {

    private static final float SIZE_MULTIPLIER = 1.5f;
    private static final float ENERGY_BONUS = 10f;

    /**
     * Wraps the given fruit properties with the large-fruit modifier.
     *
     * @param wrapped Underlying FruitProperties to decorate.
     */
    public LargeFruitDecorator(FruitProperties wrapped) {
        super(wrapped);
    }

    @Override
    public float getSize() {
        return super.getSize() * SIZE_MULTIPLIER;
    }

    @Override
    public float getEnergyDelta() {
        return super.getEnergyDelta() + ENERGY_BONUS;
    }
}
