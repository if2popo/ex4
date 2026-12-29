package pepse.world.avatar;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Manages the avatar's bounded energy resource [0, 100] and notifies registered
 * observers solely when the energy value actually changes.
 */
public class EnergyManager {

    /** Maximum energy percentage capacity. */
    public static final float MAX_ENERGY = 100f;

    /** Minimum energy percentage floor. */
    public static final float MIN_ENERGY = 0f;

    private float currentEnergy;
    private final List<Consumer<Float>> observers;

    /**
     * Constructs an EnergyManager initialized with the given energy amount, clamped to [0, 100].
     *
     * @param initialEnergy Starting energy amount.
     */
    public EnergyManager(float initialEnergy) {
        this.currentEnergy = clamp(initialEnergy);
        this.observers = new ArrayList<>();
    }

    /**
     * Returns the avatar's current energy level.
     *
     * @return Current energy in the range [0, 100].
     */
    public float getEnergy() {
        return currentEnergy;
    }

    /**
     * Checks whether the current energy meets or exceeds a required threshold.
     *
     * @param required Required energy cost.
     * @return True if currentEnergy >= required, false otherwise.
     */
    public boolean hasEnoughEnergy(float required) {
        return currentEnergy >= required;
    }

    /**
     * Adjusts the energy level by delta (clamped to [0, 100]) and notifies observers
     * if and only if the resulting energy differs from the previous value.
     *
     * @param delta Amount of energy to add (positive) or subtract (negative).
     */
    public void changeEnergy(float delta) {
        float updatedEnergy = clamp(currentEnergy + delta);
        if (Float.compare(updatedEnergy, currentEnergy) != 0) {
            currentEnergy = updatedEnergy;
            notifyObservers();
        }
    }

    /**
     * Registers a callback observer to be notified whenever energy changes,
     * and immediately invokes it once with the current energy value.
     *
     * @param observer Consumer receiving the updated energy percentage.
     */
    public void addObserver(Consumer<Float> observer) {
        if (observer != null) {
            observers.add(observer);
            observer.accept(currentEnergy);
        }
    }

    private void notifyObservers() {
        for (Consumer<Float> observer : observers) {
            observer.accept(currentEnergy);
        }
    }

    private static float clamp(float value) {
        return Math.max(MIN_ENERGY, Math.min(MAX_ENERGY, value));
    }
}
