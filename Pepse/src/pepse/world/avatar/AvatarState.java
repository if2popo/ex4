package pepse.world.avatar;

import danogl.gui.UserInputListener;

import java.awt.event.KeyEvent;

/**
 * State interface representing one of the avatar's movement states (Idle, Run, Jump).
 * Encapsulates input handling, energy updates, animation selection, and state transitions.
 */
public interface AvatarState {

    /**
     * Processes one frame of avatar behavior and returns the next active state.
     *
     * @param avatar        The avatar GameObject being controlled.
     * @param inputListener User keyboard input listener.
     * @param energyManager The avatar's energy manager.
     * @param animations    Container of preloaded avatar animations.
     * @return The AvatarState to remain in or transition to for the subsequent frame.
     */
    AvatarState update(
            Avatar avatar,
            UserInputListener inputListener,
            EnergyManager energyManager,
            AvatarAnimations animations);

    /**
     * Computes net horizontal input direction from Left/Right arrow keys.
     * Pressing both simultaneously cancels out to 0.
     *
     * @param inputListener User keyboard input listener.
     * @return -1 for left, +1 for right, or 0 if neither or both are pressed.
     */
    default int readHorizontalDirection(UserInputListener inputListener) {
        boolean leftPressed = inputListener.isKeyPressed(KeyEvent.VK_LEFT);
        boolean rightPressed = inputListener.isKeyPressed(KeyEvent.VK_RIGHT);
        return (rightPressed ? 1 : 0) - (leftPressed ? 1 : 0);
    }
}
