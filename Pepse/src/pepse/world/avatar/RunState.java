package pepse.world.avatar;

import danogl.gui.UserInputListener;

/**
 * Represents the grounded running state where the avatar moves horizontally at an energy cost.
 */
public class RunState extends GroundedState {

    /** Energy consumed per update while running on the ground. */
    static final float RUN_ENERGY_COST = 2f;

    /**
     * Updates the avatar while running on the ground, transitioning to JumpState on jump/fall
     * or back to IdleState when input stops or energy runs below the required cost.
     *
     * @param avatar        The avatar instance.
     * @param inputListener Keyboard input listener.
     * @param energyManager Avatar energy manager.
     * @param animations    Avatar animations provider.
     * @return The active AvatarState after processing this frame.
     */
    @Override
    public AvatarState update(
            Avatar avatar,
            UserInputListener inputListener,
            EnergyManager energyManager,
            AvatarAnimations animations) {
        AvatarState airState = checkAirborneOrJump(
                avatar, inputListener, energyManager, animations);
        if (airState != null) {
            return airState;
        }

        int horizontalDir = readHorizontalDirection(inputListener);
        if (horizontalDir == 0 || !energyManager.hasEnoughEnergy(RUN_ENERGY_COST)) {
            return new IdleState().update(avatar, inputListener, energyManager, animations);
        }

        applyRunningFrame(avatar, horizontalDir, energyManager, animations);
        return this;
    }

    /**
     * Applies one frame of grounded horizontal movement, energy deduction, and run animation.
     *
     * @param avatar        The avatar instance.
     * @param horizontalDir Direction of movement (-1 left, +1 right).
     * @param energyManager Avatar energy manager.
     * @param animations    Avatar animations provider.
     */
    void applyRunningFrame(
            Avatar avatar,
            int horizontalDir,
            EnergyManager energyManager,
            AvatarAnimations animations) {
        energyManager.changeEnergy(-RUN_ENERGY_COST);
        avatar.applyHorizontalMovement(horizontalDir);
        avatar.applyAnimation(animations.getRunAnimation());
    }
}
