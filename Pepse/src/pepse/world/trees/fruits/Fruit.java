package pepse.world.trees.fruits;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.components.ScheduledTask;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;
import pepse.world.avatar.Avatar;

import java.util.function.Consumer;

/**
 * Visual GameObject representation of an edible fruit on a tree canopy.
 * Disappears upon avatar collision, applies its FruitProperties energy delta via callback,
 * and respawns after one full day-night cycle with its original properties intact.
 */
public class Fruit extends GameObject {

    /** Tag identifying fruit objects. */
    public static final String TAG = "fruit";

    private static final float HIDDEN_OPACITY = 0f;
    private static final float VISIBLE_OPACITY = 1f;

    private final FruitProperties properties;
    private final Consumer<Float> onEatCallback;
    private final float cycleLength;
    private boolean isEdible;

    /**
     * Constructs a circular Fruit GameObject configured from the supplied FruitProperties.
     *
     * @param topLeftCorner Top-left world coordinates of the fruit.
     * @param properties    Data/trait object defining color, size, and energy delta.
     * @param onEatCallback Callback invoked with the energy delta when eaten by the avatar.
     * @param cycleLength   Duration in seconds after which a consumed fruit respawns.
     */
    public Fruit(
            Vector2 topLeftCorner,
            FruitProperties properties,
            Consumer<Float> onEatCallback,
            float cycleLength) {
        super(
                topLeftCorner,
                Vector2.ONES.mult(properties.getSize()),
                new OvalRenderable(properties.getColor()));
        this.properties = properties;
        this.onEatCallback = onEatCallback;
        this.cycleLength = cycleLength;
        this.isEdible = true;
        setTag(TAG);
    }

    /**
     * Restricts fruit collisions to the avatar and only while the fruit is currently edible.
     *
     * @param other Candidate GameObject for collision.
     * @return True if currently edible and colliding with the avatar.
     */
    @Override
    public boolean shouldCollideWith(GameObject other) {
        return isEdible
                && Avatar.TAG.equals(other.getTag())
                && super.shouldCollideWith(other);
    }

    /**
     * Consumes the fruit when the avatar touches it.
     *
     * @param other     Colliding GameObject.
     * @param collision Collision details.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if (isEdible && Avatar.TAG.equals(other.getTag())) {
            consume();
        }
    }

    private void consume() {
        isEdible = false;
        renderer().setOpaqueness(HIDDEN_OPACITY);
        if (onEatCallback != null) {
            onEatCallback.accept(properties.getEnergyDelta());
        }
        new ScheduledTask(this, cycleLength, false, this::respawn);
    }

    private void respawn() {
        isEdible = true;
        renderer().setOpaqueness(VISIBLE_OPACITY);
    }
}
