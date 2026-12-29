package pepse.world.trees;

import danogl.GameObject;
import danogl.util.Vector2;
import pepse.GameLayers;
import pepse.world.Block;
import pepse.world.trees.fruits.Fruit;
import pepse.world.trees.fruits.FruitFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Factory that assembles a single procedural tree (trunk, canopy leaves, and fruits)
 * categorized by target rendering/collision layers.
 */
public class TreeFactory {

    private static final int MIN_TRUNK_HEIGHT_BLOCKS = 5;
    private static final int MAX_TRUNK_HEIGHT_BLOCKS = 9;
    private static final int CANOPY_RADIUS_BLOCKS = 2;
    private static final double LEAF_PROBABILITY = 0.70;
    private static final double FRUIT_PROBABILITY = 0.12;

    private final Consumer<Float> onFruitEaten;
    private final float cycleLength;
    private final FruitFactory fruitFactory;

    /**
     * Constructs a TreeFactory.
     *
     * @param onFruitEaten Callback invoked when the avatar eats a fruit from any tree.
     * @param cycleLength  Day-night cycle duration in seconds for fruit respawning.
     */
    public TreeFactory(Consumer<Float> onFruitEaten, float cycleLength) {
        this.onFruitEaten = onFruitEaten;
        this.cycleLength = cycleLength;
        this.fruitFactory = new FruitFactory();
    }

    /**
     * Creates a complete tree rooted at (x, groundHeight) using the provided seeded Random.
     *
     * @param x            Horizontal grid-aligned world coordinate of the trunk.
     * @param groundHeight Ground surface y-coordinate at x.
     * @param random       Deterministic Random instance seeded for this x-coordinate.
     * @return Map of layer IDs to the created trunk, leaf, and fruit GameObjects.
     */
    public Map<Integer, List<GameObject>> createTree(
            int x,
            float groundHeight,
            Random random) {
        int heightSpan = MAX_TRUNK_HEIGHT_BLOCKS - MIN_TRUNK_HEIGHT_BLOCKS + 1;
        int trunkHeightBlocks = MIN_TRUNK_HEIGHT_BLOCKS + random.nextInt(heightSpan);

        List<GameObject> trunks = new ArrayList<>(1);
        GameObject trunk = Trunk.create(x, groundHeight, trunkHeightBlocks);
        trunks.add(trunk);

        float trunkTopY = groundHeight - trunkHeightBlocks * Block.SIZE;
        List<GameObject> leaves = new ArrayList<>();
        List<GameObject> fruits = new ArrayList<>();

        for (int dx = -CANOPY_RADIUS_BLOCKS; dx <= CANOPY_RADIUS_BLOCKS; dx++) {
            for (int dy = -CANOPY_RADIUS_BLOCKS; dy <= CANOPY_RADIUS_BLOCKS; dy++) {
                Vector2 cellTopLeft = new Vector2(
                        x + dx * Block.SIZE,
                        trunkTopY + dy * Block.SIZE);

                if (random.nextDouble() < LEAF_PROBABILITY) {
                    leaves.add(Leaf.create(cellTopLeft, random));
                }
                if (random.nextDouble() < FRUIT_PROBABILITY) {
                    Fruit fruit = fruitFactory.createFruit(
                            cellTopLeft, random, onFruitEaten, cycleLength);
                    fruits.add(fruit);
                }
            }
        }

        Map<Integer, List<GameObject>> treeObjects = new HashMap<>();
        treeObjects.put(GameLayers.GROUND_AND_TRUNK_LAYER, trunks);
        treeObjects.put(GameLayers.LEAF_LAYER, leaves);
        treeObjects.put(GameLayers.FRUIT_LAYER, fruits);
        return treeObjects;
    }
}
