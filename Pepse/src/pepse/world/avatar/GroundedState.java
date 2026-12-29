package pepse.world.avatar;

import danogl.gui.UserInputListener;

import java.awt.event.KeyEvent;

/**
 * Abstract base state for states in which the avatar is standing on solid ground or a trunk.
 * Centralizes ledge-fall detection and grounded jump initiation.
 */
public abstract class GroundedState implements AvatarState {

    /** Energy cost required to initiate a regular jump from the ground. */
    protected static final float JUMP_ENERGY_COST = 20f;

    /**
     * Checks if the avatar walked off a ledge or initiated a grounded jump.
     *
     * @param avatar        The avatar instance.
     * @param inputListener Keyboard input listener.
     * @param energyManager Avatar energy manager.
     * @param animations    Avatar animations provider.
     * @return A new JumpState if airborne or jumping, or null if still grounded.
     */
    protected AvatarState checkAirborneOrJump(
            Avatar avatar,
            UserInputListener inputListener,
            EnergyManager energyManager,
            AvatarAnimations animations) {
        if (!avatar.isOnGround()) {
            return new JumpState().update(avatar, inputListener, energyManager, animations);
        }

        if (inputListener.isKeyPressed(KeyEvent.VK_SPACE)
                && energyManager.hasEnoughEnergy(JUMP_ENERGY_COST)) {
            energyManager.changeEnergy(-JUMP_ENERGY_COST);
            int horizontalDir = readHorizontalDirection(inputListener);
            avatar.applyHorizontalMovement(horizontalDir);
            avatar.performJump();
            avatar.applyAnimation(horizontalDir != 0
                    ? animations.getRunAnimation()
                    : animations.getJumpAnimation());
            return new JumpState();
        }
        return null;
    }
}
