package pepse.world.trees.fruits;

import pepse.utils.ColorSupplier;

import java.awt.Color;

/**
 * Decorator representing a golden fruit: blends its color with gold and doubles its energy.
 */
public class GoldenFruitDecorator extends FruitDecorator {

    private static final float GOLD_BLEND_RATIO = 0.7f;
    private static final float ENERGY_MULTIPLIER = 2f;

    /**
     * Wraps the given fruit properties with the golden-fruit modifier.
     *
     * @param wrapped Underlying FruitProperties to decorate.
     */
    public GoldenFruitDecorator(FruitProperties wrapped) {
        super(wrapped);
    }

    @Override
    public Color getColor() {
        return ColorSupplier.blendGold(super.getColor(), GOLD_BLEND_RATIO);
    }

    @Override
    public float getEnergyDelta() {
        return super.getEnergyDelta() * ENERGY_MULTIPLIER;
    }
}
