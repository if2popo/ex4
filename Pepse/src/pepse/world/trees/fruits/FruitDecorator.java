package pepse.world.trees.fruits;

import java.awt.Color;

/**
 * Abstract Decorator base class for dynamically composing special fruit traits
 * on top of an existing FruitProperties instance.
 */
public abstract class FruitDecorator implements FruitProperties {

    /** The underlying FruitProperties instance wrapped by this decorator. */
    protected final FruitProperties wrapped;

    /**
     * Constructs a FruitDecorator wrapping the given FruitProperties.
     *
     * @param wrapped Underlying FruitProperties component to decorate.
     */
    protected FruitDecorator(FruitProperties wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public Color getColor() {
        return wrapped.getColor();
    }

    @Override
    public float getEnergyDelta() {
        return wrapped.getEnergyDelta();
    }

    @Override
    public float getSize() {
        return wrapped.getSize();
    }
}
