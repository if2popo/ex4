package pepse.world.avatar;

import danogl.gui.UserInputListener;

import java.awt.event.KeyEvent;

/**
 * Represents the airborne state (jumping or falling), allowing energy-free horizontal steering
 * and a single mid-air double jump while descending if sufficient energy is available.
 */
public class JumpState implements AvatarState {

    private static final float DOUBLE_JUMP_ENERGY_COST = 50f;

    private boolean hasDoubleJumped;

    /**
     * Constructs a new JumpState with double-jump capability initially available.
     */
    public JumpState() {
        this.hasDoubleJumped = false;
    }

    /**
     * Updates airborne movement, checks for landing or double jump, and selects air animation.
     *
     * @param avatar        The avatar instance.
     * @param inputListener Keyboard input listener.
     * @param energyManager Avatar energy manager.
     * @param animations    Avatar animations provider.
     * @return IdleState/RunState upon landing, or this JumpState while still airborne.
     */
    @Override
    public AvatarState update(
            Avatar avatar,
            UserInputListener inputListener,
            EnergyManager energyManager,
            AvatarAnimations animations) {
        if (avatar.isOnGround()) {
            return new IdleState().update(avatar, inputListener, energyManager, animations);
        }

        int horizontalDir = readHorizontalDirection(inputListener);
        avatar.applyHorizontalMovement(horizontalDir);

        if (!hasDoubleJumped
                && avatar.isFalling()
                && inputListener.isKeyPressed(KeyEvent.VK_SPACE)
                && energyManager.hasEnoughEnergy(DOUBLE_JUMP_ENERGY_COST)) {
            hasDoubleJumped = true;
            energyManager.changeEnergy(-DOUBLE_JUMP_ENERGY_COST);
            avatar.performJump();
        }

        avatar.applyAnimation(horizontalDir != 0
                ? animations.getRunAnimation()
                : animations.getJumpAnimation());
        return this;
    }
}
