package pepse.world.avatar;

import danogl.gui.ImageReader;
import danogl.gui.rendering.AnimationRenderable;

/**
 * Loads and holds the sprite animations corresponding to the avatar's movement states.
 */
public class AvatarAnimations {

    private static final double TIME_BETWEEN_CLIPS = 0.15;

    private static final String[] IDLE_IMAGE_PATHS = {
            "assets/idle_0.png",
            "assets/idle_1.png",
            "assets/idle_2.png",
            "assets/idle_3.png"
    };

    private static final String[] RUN_IMAGE_PATHS = {
            "assets/run_0.png",
            "assets/run_1.png",
            "assets/run_2.png",
            "assets/run_3.png",
            "assets/run_4.png",
            "assets/run_5.png"
    };

    private static final String[] JUMP_IMAGE_PATHS = {
            "assets/jump_0.png",
            "assets/jump_1.png",
            "assets/jump_2.png",
            "assets/jump_3.png"
    };

    private final AnimationRenderable idleAnimation;
    private final AnimationRenderable runAnimation;
    private final AnimationRenderable jumpAnimation;

    /**
     * Loads the idle, run, and jump animations using relative asset paths.
     *
     * @param imageReader Engine image reader used to load sprite frames.
     */
    public AvatarAnimations(ImageReader imageReader) {
        this.idleAnimation = new AnimationRenderable(
                IDLE_IMAGE_PATHS, imageReader, true, TIME_BETWEEN_CLIPS);
        this.runAnimation = new AnimationRenderable(
                RUN_IMAGE_PATHS, imageReader, true, TIME_BETWEEN_CLIPS);
        this.jumpAnimation = new AnimationRenderable(
                JUMP_IMAGE_PATHS, imageReader, true, TIME_BETWEEN_CLIPS);
    }

    /**
     * Returns the animation for the grounded idle state.
     *
     * @return Idle AnimationRenderable.
     */
    public AnimationRenderable getIdleAnimation() {
        return idleAnimation;
    }

    /**
     * Returns the animation for horizontal movement (running on ground or moving sideways in air).
     *
     * @return Run AnimationRenderable.
     */
    public AnimationRenderable getRunAnimation() {
        return runAnimation;
    }

    /**
     * Returns the animation for vertical airborne movement (jumping/falling straight).
     *
     * @return Jump AnimationRenderable.
     */
    public AnimationRenderable getJumpAnimation() {
        return jumpAnimation;
    }
}
