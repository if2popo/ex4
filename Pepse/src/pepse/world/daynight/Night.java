package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;

import java.awt.Color;

/**
 * Factory utility that creates the full-screen darkness overlay cycling smoothly
 * between noon transparency and midnight opacity.
 */
public class Night {

    private static final Float MIDNIGHT_OPACITY = 0.5f;
    private static final Float NOON_OPACITY = 0f;
    private static final float HALF_DAY_FACTOR = 0.5f;
    private static final String NIGHT_TAG = "night";

    /**
     * Creates the camera-space night overlay and attaches its cyclic opacity transition.
     *
     * @param windowDimensions Dimensions of the game window in pixels.
     * @param cycleLength      Duration of a full day-night cycle in seconds.
     * @return The configured night GameObject.
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength) {
        GameObject night = new GameObject(
                Vector2.ZERO,
                windowDimensions,
                new RectangleRenderable(Color.BLACK));
        night.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        night.setTag(NIGHT_TAG);

        new Transition<>(
                night,
                night.renderer()::setOpaqueness,
                NOON_OPACITY,
                MIDNIGHT_OPACITY,
                Transition.CUBIC_INTERPOLATOR_FLOAT,
                cycleLength * HALF_DAY_FACTOR,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null);

        return night;
    }
}
