package pepse.world.trees;

import danogl.GameObject;
import danogl.components.ScheduledTask;
import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;
import pepse.utils.ColorSupplier;
import pepse.world.Block;

import java.awt.Color;
import java.util.Random;

/**
 * Factory utility responsible for creating tree canopy leaves and scheduling their
 * staggered wind-sway transitions.
 */
public final class Leaf {

    /** Tag identifying canopy leaf objects. */
    public static final String TAG = "leaf";

    private static final Color BASE_LEAF_COLOR = new Color(50, 200, 30);
    private static final float MAX_INITIAL_WIND_DELAY = 1.5f;
    private static final float MIN_SWAY_ANGLE = -7f;
    private static final float MAX_SWAY_ANGLE = 7f;
    private static final float ANGLE_TRANSITION_TIME = 2.0f;
    private static final float WIDTH_SHRINK_FACTOR = 0.88f;
    private static final float WIDTH_TRANSITION_TIME = 2.3f;

    private Leaf() {
        // Prevent instantiation of utility class.
    }

    /**
     * Creates a single square leaf GameObject and schedules its wind animations after
     * a seeded random delay so leaves rustle asynchronously.
     *
     * @param topLeftCorner Top-left world coordinates of the leaf.
     * @param random        Seeded Random generator for staggered wind delay.
     * @return The configured leaf GameObject.
     */
    public static GameObject create(Vector2 topLeftCorner, Random random) {
        Color leafColor = ColorSupplier.approximateColor(BASE_LEAF_COLOR);
        GameObject leaf = new GameObject(
                topLeftCorner,
                Vector2.ONES.mult(Block.SIZE),
                new RectangleRenderable(leafColor));
        leaf.setTag(TAG);

        float initialDelay = random.nextFloat() * MAX_INITIAL_WIND_DELAY;
        new ScheduledTask(
                leaf,
                initialDelay,
                false,
                () -> startWindTransitions(leaf));

        return leaf;
    }

    private static void startWindTransitions(GameObject leaf) {
        new Transition<>(
                leaf,
                leaf.renderer()::setRenderableAngle,
                MIN_SWAY_ANGLE,
                MAX_SWAY_ANGLE,
                Transition.CUBIC_INTERPOLATOR_FLOAT,
                ANGLE_TRANSITION_TIME,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null);

        Vector2 initialDimensions = Vector2.ONES.mult(Block.SIZE);
        Vector2 narrowedDimensions = new Vector2(
                Block.SIZE * WIDTH_SHRINK_FACTOR,
                Block.SIZE);
        new Transition<>(
                leaf,
                leaf::setDimensions,
                initialDimensions,
                narrowedDimensions,
                Transition.CUBIC_INTERPOLATOR_VECTOR,
                WIDTH_TRANSITION_TIME,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null);
    }
}
