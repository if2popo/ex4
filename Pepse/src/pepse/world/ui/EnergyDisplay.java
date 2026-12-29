package pepse.world.ui;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;

/**
 * HUD element displaying the avatar's current energy percentage in screen coordinates.
 * Updated strictly via an event-driven observer callback rather than per-frame polling.
 */
public class EnergyDisplay extends GameObject {

    private static final String ENERGY_FORMAT = "%d%%";
    private static final String UI_TAG = "energyDisplay";

    private final TextRenderable textRenderable;

    /**
     * Constructs an EnergyDisplay pinned to camera coordinates.
     *
     * @param topLeftCorner Top-left screen position of the display.
     * @param dimensions    Width and height of the text bounding box.
     * @param initialEnergy Initial energy value to display.
     */
    public EnergyDisplay(Vector2 topLeftCorner, Vector2 dimensions, float initialEnergy) {
        this(topLeftCorner, dimensions, new TextRenderable(formatEnergy(initialEnergy)));
    }

    private EnergyDisplay(
            Vector2 topLeftCorner,
            Vector2 dimensions,
            TextRenderable textRenderable) {
        super(topLeftCorner, dimensions, textRenderable);
        this.textRenderable = textRenderable;
        setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        setTag(UI_TAG);
    }

    /**
     * Callback target invoked whenever the avatar's energy changes.
     *
     * @param newEnergy Updated energy percentage in [0, 100].
     */
    public void updateEnergy(float newEnergy) {
        textRenderable.setString(formatEnergy(newEnergy));
    }

    private static String formatEnergy(float energy) {
        return String.format(ENERGY_FORMAT, Math.round(energy));
    }
}
