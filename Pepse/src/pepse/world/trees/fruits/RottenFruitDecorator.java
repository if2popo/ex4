package pepse.world.trees.fruits;

import java.awt.Color;

/**
 * Decorator representing a rotten fruit: darkens its color and subtracts 30 energy units.
 */
public class RottenFruitDecorator extends FruitDecorator {

    private static final float ENERGY_PENALTY = 30f;

    /**
     * Wraps the given fruit properties with the rotten-fruit modifier.
     *
     * @param wrapped Underlying FruitProperties to decorate.
     */
    public RottenFruitDecorator(FruitProperties wrapped) {
        super(wrapped);
    }

    @Override
    public Color getColor() {
        return super.getColor().darker().darker();
    }

    @Override
    public float getEnergyDelta() {
        return super.getEnergyDelta() - ENERGY_PENALTY;
    }
}
