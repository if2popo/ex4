package pepse.world.trees.fruits;

import java.awt.Color;

/**
 * Component interface defining the data and behavioral attributes of a tree fruit.
 * Decouples fruit properties (color, energy effect, size) from the Fruit GameObject view.
 */
public interface FruitProperties {

    /**
     * Returns the visual display color of the fruit.
     *
     * @return Fruit Color.
     */
    Color getColor();

    /**
     * Returns the net energy change granted (or deducted, if negative) when eaten.
     *
     * @return Energy delta in percentage units.
     */
    float getEnergyDelta();

    /**
     * Returns the diameter of the fruit in pixels.
     *
     * @return Fruit diameter in pixels.
     */
    float getSize();
}
