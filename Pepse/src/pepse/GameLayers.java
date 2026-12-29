package pepse;

import danogl.collisions.Layer;

/**
 * Defines all rendering and collision layer constants used across the PEPSE simulation.
 * Layers are ordered from lowest draw order (drawn furthest in the background)
 * to highest draw order (drawn closest to the viewer).
 */
public final class GameLayers {

    /** Layer for the static sky background rectangle. */
    public static final int SKY_LAYER = Layer.BACKGROUND;

    /** Layer for the sun halo, rendered behind the sun and terrain. */
    public static final int HALO_LAYER = Layer.BACKGROUND + 1;

    /** Layer for the sun orb, rendered in front of its halo and behind terrain/trees. */
    public static final int SUN_LAYER = Layer.BACKGROUND + 2;

    /**
     * Layer for deep underground terrain blocks that the avatar cannot directly reach,
     * excluding them from collision checks for performance optimization.
     */
    public static final int UNDERGROUND_LAYER = Layer.STATIC_OBJECTS - 10;

    /** Layer for collidable surface terrain blocks and solid tree trunks. */
    public static final int GROUND_AND_TRUNK_LAYER = Layer.STATIC_OBJECTS;

    /** Layer for tree leaves (non-collidable, rendered in front of trunks). */
    public static final int LEAF_LAYER = Layer.STATIC_OBJECTS + 10;

    /** Layer for tree fruits (collidable only with the avatar, rendered on top of leaves). */
    public static final int FRUIT_LAYER = Layer.STATIC_OBJECTS + 20;

    /** Layer for the player-controlled avatar. */
    public static final int AVATAR_LAYER = Layer.DEFAULT;

    /** Layer for the full-screen night darkness overlay. */
    public static final int NIGHT_LAYER = Layer.FOREGROUND;

    /** Layer for HUD/UI elements such as the energy percentage display. */
    public static final int UI_LAYER = Layer.UI;

    private GameLayers() {
        // Prevent instantiation of utility class.
    }
}
