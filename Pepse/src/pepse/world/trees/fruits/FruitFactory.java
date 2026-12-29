package pepse.world.trees.fruits;

import danogl.util.Vector2;
import pepse.world.Block;

import java.util.Random;
import java.util.function.Consumer;

/**
 * Factory that builds Fruit instances by probabilistically decorating BasicFruitProperties
 * with Large (1/3), Golden (1/4), and Rotten (1/5) modifiers in deterministic order.
 */
public class FruitFactory {

    private static final double LARGE_PROBABILITY = 1.0 / 3.0;
    private static final double GOLDEN_PROBABILITY = 1.0 / 4.0;
    private static final double ROTTEN_PROBABILITY = 1.0 / 5.0;
    private static final float HALF_FACTOR = 0.5f;

    /**
     * Creates a randomly decorated Fruit centered within the given canopy grid cell.
     * Decorator application order: Large -> Golden -> Rotten.
     *
     * @param cellTopLeft   Top-left world position of the canopy block cell.
     * @param random        Seeded Random generator for reproducible trait selection.
     * @param onEatCallback Callback invoked with energy delta when the fruit is eaten.
     * @param cycleLength   Full day-night cycle duration in seconds for respawning.
     * @return The newly constructed Fruit GameObject.
     */
    public Fruit createFruit(
            Vector2 cellTopLeft,
            Random random,
            Consumer<Float> onEatCallback,
            float cycleLength) {
        FruitProperties properties = new BasicFruitProperties();
        if (random.nextDouble() < LARGE_PROBABILITY) {
            properties = new LargeFruitDecorator(properties);
        }
        if (random.nextDouble() < GOLDEN_PROBABILITY) {
            properties = new GoldenFruitDecorator(properties);
        }
        if (random.nextDouble() < ROTTEN_PROBABILITY) {
            properties = new RottenFruitDecorator(properties);
        }

        Vector2 cellCenter = cellTopLeft.add(Vector2.ONES.mult(Block.SIZE * HALF_FACTOR));
        Vector2 fruitTopLeft = cellCenter.subtract(
                Vector2.ONES.mult(properties.getSize() * HALF_FACTOR));
        return new Fruit(fruitTopLeft, properties, onEatCallback, cycleLength);
    }
}
