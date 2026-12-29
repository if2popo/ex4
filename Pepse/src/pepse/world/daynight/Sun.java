package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;

import java.awt.Color;

/**
 * Factory utility that creates the sun GameObject and animates its circular orbit
 * around the center of the horizon over each day-night cycle.
 */
public class Sun {

    private static final float SUN_DIAMETER = 90f;
    private static final float HORIZON_HEIGHT_RATIO = 2.0f / 3.0f;
    private static final float HALF_FACTOR = 0.5f;
    private static final float INITIAL_ANGLE = 0f;
    private static final float FULL_CIRCLE_DEGREES = 360f;
    private static final String SUN_TAG = "sun";

    /**
     * Creates the camera-space sun GameObject and attaches its 360-degree orbital transition.
     *
     * @param windowDimensions Dimensions of the game window in pixels.
     * @param cycleLength      Duration of one complete solar revolution in seconds.
     * @return The configured sun GameObject.
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength) {
        float centerX = windowDimensions.x() * HALF_FACTOR;
        float horizonY = windowDimensions.y() * HORIZON_HEIGHT_RATIO;

        Vector2 cycleCenter = new Vector2(centerX, horizonY);
        Vector2 initialSunCenter = new Vector2(centerX, horizonY * HALF_FACTOR);
        Vector2 sunDimensions = Vector2.ONES.mult(SUN_DIAMETER);
        Vector2 topLeftCorner = initialSunCenter.subtract(sunDimensions.mult(HALF_FACTOR));

        GameObject sun = new GameObject(
                topLeftCorner,
                sunDimensions,
                new OvalRenderable(Color.YELLOW));
        sun.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sun.setTag(SUN_TAG);

        new Transition<>(
                sun,
                (Float angle) -> sun.setCenter(
                        initialSunCenter.subtract(cycleCenter)
                                .rotated(angle)
                                .add(cycleCenter)),
                INITIAL_ANGLE,
                FULL_CIRCLE_DEGREES,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                cycleLength,
                Transition.TransitionType.TRANSITION_LOOP,
                null);

        return sun;
    }
}
