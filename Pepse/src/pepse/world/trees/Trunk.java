package pepse.world.trees;

import danogl.GameObject;
import danogl.components.GameObjectPhysics;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;
import pepse.utils.ColorSupplier;
import pepse.world.Block;

import java.awt.Color;

/**
 * Factory utility responsible for creating solid, immovable tree trunks.
 */
public final class Trunk {

    /** Tag identifying tree trunk objects for avatar solid-surface collisions. */
    public static final String TAG = "trunk";

    private static final Color BASE_TRUNK_COLOR = new Color(100, 50, 20);

    private Trunk() {
        // Prevent instantiation of utility class.
    }

    /**
     * Creates a single solid vertical rectangle representing a tree trunk rooted on the ground.
     *
     * @param x              Aligned horizontal world coordinate of the trunk column.
     * @param groundHeight   Y-coordinate of the ground surface at x.
     * @param heightInBlocks Height of the trunk measured in Block.SIZE units.
     * @return The configured immovable trunk GameObject.
     */
    public static GameObject create(int x, float groundHeight, int heightInBlocks) {
        float trunkHeightPixels = heightInBlocks * Block.SIZE;
        Vector2 topLeftCorner = new Vector2(x, groundHeight - trunkHeightPixels);
        Vector2 dimensions = new Vector2(Block.SIZE, trunkHeightPixels);
        Color trunkColor = ColorSupplier.approximateColor(BASE_TRUNK_COLOR);

        GameObject trunk = new GameObject(
                topLeftCorner,
                dimensions,
                new RectangleRenderable(trunkColor));
        trunk.physics().preventIntersectionsFromDirection(Vector2.ZERO);
        trunk.physics().setMass(GameObjectPhysics.IMMOVABLE_MASS);
        trunk.setTag(TAG);
        return trunk;
    }
}
