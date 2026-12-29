package pepse.world.avatar;

import danogl.gui.UserInputListener;

/**
 * Represents the grounded idle state where the avatar stands still and regenerates energy.
 */
public class IdleState extends GroundedState {

    private static final float IDLE_ENERGY_GAIN = 1f;

    /**
     * Updates the avatar while grounded and stationary, transitioning to JumpState or RunState
     * when valid input and sufficient energy are present.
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
        if (horizontalDir != 0 && energyManager.hasEnoughEnergy(RunState.RUN_ENERGY_COST)) {
            RunState runState = new RunState();
            runState.applyRunningFrame(avatar, horizontalDir, energyManager, animations);
            return runState;
        }

        avatar.applyHorizontalMovement(0);
        energyManager.changeEnergy(IDLE_ENERGY_GAIN);
        avatar.applyAnimation(animations.getIdleAnimation());
        return this;
    }
}
