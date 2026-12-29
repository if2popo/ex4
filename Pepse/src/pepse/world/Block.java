package pepse.world;

import danogl.GameObject;
import danogl.components.GameObjectPhysics;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Represents a fixed-size, immovable square building block in the world.
 */
public class Block extends GameObject {

    /** Fixed width and height of a single world block in pixels. */
    public static final int SIZE = 30;

    /**
     * Constructs an immovable Block at the specified top-left position.
     *
     * @param topLeftCorner Top-left world coordinates of the block.
     * @param renderable    Visual representation of the block.
     */
    public Block(Vector2 topLeftCorner, Renderable renderable) {
        super(topLeftCorner, Vector2.ONES.mult(SIZE), renderable);
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        physics().setMass(GameObjectPhysics.IMMOVABLE_MASS);
    }
}
