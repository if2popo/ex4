package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;

import java.awt.Color;

/**
 * Factory utility that creates a translucent halo following the sun's center every frame.
 */
public class SunHalo {

    private static final Color HALO_COLOR = new Color(255, 255, 0, 20);
    private static final float HALO_SCALE_FACTOR = 1.75f;
    private static final float HALF_FACTOR = 0.5f;
    private static final String SUN_HALO_TAG = "sunHalo";

    /**
     * Creates a translucent circular halo attached via a frame-update component to track the sun.
     *
     * @param sun The sun GameObject around which the halo should remain centered.
     * @return The configured sun halo GameObject.
     */
    public static GameObject create(GameObject sun) {
        Vector2 haloDimensions = sun.getDimensions().mult(HALO_SCALE_FACTOR);
        Vector2 initialTopLeft = sun.getCenter().subtract(haloDimensions.mult(HALF_FACTOR));

        GameObject sunHalo = new GameObject(
                initialTopLeft,
                haloDimensions,
                new OvalRenderable(HALO_COLOR));
        sunHalo.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sunHalo.setTag(SUN_HALO_TAG);
        sunHalo.addComponent(deltaTime -> sunHalo.setCenter(sun.getCenter()));

        return sunHalo;
    }
}
