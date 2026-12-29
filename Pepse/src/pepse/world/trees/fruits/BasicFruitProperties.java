package pepse.world.trees.fruits;

import pepse.world.Block;

import java.awt.Color;

/**
 * Base FruitProperties implementation representing a standard red fruit
 * of size one block that restores 20 energy units.
 */
public class BasicFruitProperties implements FruitProperties {

    private static final Color BASE_COLOR = Color.RED;
    private static final float BASE_ENERGY = 20f;
    private static final float BASE_SIZE = Block.SIZE;

    /**
     * Returns the base red color of a standard fruit.
     *
     * @return Color.RED.
     */
    @Override
    public Color getColor() {
        return BASE_COLOR;
    }

    /**
     * Returns the base energy restored by a standard fruit (20 units).
     *
     * @return Base energy delta (20).
     */
    @Override
    public float getEnergyDelta() {
        return BASE_ENERGY;
    }

    /**
     * Returns the base diameter of a standard fruit (one Block.SIZE).
     *
     * @return Base diameter in pixels.
     */
    @Override
    public float getSize() {
        return BASE_SIZE;
    }
}
