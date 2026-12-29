package pepse.world.avatar;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.world.Terrain;
import pepse.world.trees.Trunk;

import java.util.function.Consumer;

/**
 * Represents the player-controlled avatar in the simulation.
 * Delegates state-dependent movement, energy rules, and animation switching to AvatarState.
 */
public class Avatar extends GameObject {

    /** Tag identifying the avatar GameObject in collision callbacks. */
    public static final String TAG = "avatar";

    /** Width and height of the avatar in pixels. */
    public static final float SIZE = 50f;

    private static final float VELOCITY_X = 400f;
    private static final float JUMP_VELOCITY_Y = -650f;
    private static final float GRAVITY = 600f;
    private static final String INITIAL_IMAGE_PATH = "assets/idle_0.png";

    private final UserInputListener inputListener;
    private final EnergyManager energyManager;
    private final AvatarAnimations animations;
    private AvatarState currentState;
    private boolean onGround;

    /**
     * Constructs an Avatar at the given top-left world position.
     *
     * @param topLeftCorner Initial top-left position of the avatar.
     * @param inputListener Listener for reading player keyboard input.
     * @param imageReader   Reader for loading the avatar's sprite assets.
     */
    public Avatar(
            Vector2 topLeftCorner,
            UserInputListener inputListener,
            ImageReader imageReader) {
        super(
                topLeftCorner,
                Vector2.ONES.mult(SIZE),
                imageReader.readImage(INITIAL_IMAGE_PATH, true));
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        transform().setAccelerationY(GRAVITY);
        setTag(TAG);

        this.inputListener = inputListener;
        this.energyManager = new EnergyManager(EnergyManager.MAX_ENERGY);
        this.animations = new AvatarAnimations(imageReader);
        this.currentState = new IdleState();
        this.onGround = true;
        applyAnimation(animations.getIdleAnimation());
    }

    /**
     * Updates physics, delegates behavior to the current AvatarState, and resets ground contact
     * prior to the engine's collision pass.
     *
     * @param deltaTime Time elapsed since the previous frame in seconds.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        currentState = currentState.update(this, inputListener, energyManager, animations);
        onGround = false;
    }

    /**
     * Handles initial collision contact with ground or tree trunks to stabilize landing.
     *
     * @param other     The GameObject collided with.
     * @param collision Collision metadata including normal and penetration area.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        handleSolidCollision(other, collision);
    }

    /**
     * Maintains grounded status while resting continuously on solid ground or a tree trunk.
     *
     * @param other     The GameObject in ongoing contact.
     * @param collision Collision metadata including normal and penetration area.
     */
    @Override
    public void onCollisionStay(GameObject other, Collision collision) {
        super.onCollisionStay(other, collision);
        handleSolidCollision(other, collision);
    }

    /**
     * Adjusts the avatar's energy by the given delta (e.g., when consuming a fruit).
     *
     * @param delta Energy amount to add or subtract.
     */
    public void addEnergy(float delta) {
        energyManager.changeEnergy(delta);
    }

    /**
     * Registers an observer to be notified whenever the avatar's energy level changes.
     *
     * @param observer Callback receiving the new energy percentage.
     */
    public void addEnergyObserver(Consumer<Float> observer) {
        energyManager.addObserver(observer);
    }

    boolean isOnGround() {
        return onGround;
    }

    boolean isFalling() {
        return getVelocity().y() > 0f;
    }

    void applyHorizontalMovement(int horizontalDir) {
        transform().setVelocityX(horizontalDir * VELOCITY_X);
        if (horizontalDir != 0) {
            renderer().setIsFlippedHorizontally(horizontalDir < 0);
        }
    }

    void performJump() {
        transform().setVelocityY(JUMP_VELOCITY_Y);
        onGround = false;
    }

    void applyAnimation(Renderable targetAnimation) {
        if (renderer().getRenderable() != targetAnimation) {
            renderer().setRenderable(targetAnimation);
        }
    }

    private void handleSolidCollision(GameObject other, Collision collision) {
        String otherTag = other.getTag();
        boolean isSolidSurface = Terrain.GROUND_TAG.equals(otherTag)
                || Trunk.TAG.equals(otherTag);
        if (!isSolidSurface) {
            return;
        }

        Vector2 penetration = collision.getPenetrationArea();
        boolean isTopLanding = collision.getNormal().y() < 0f
                && penetration.x() >= penetration.y();
        if (isTopLanding) {
            onGround = true;
            if (isFalling()) {
                transform().setVelocityY(0f);
            }
        }
    }
}
