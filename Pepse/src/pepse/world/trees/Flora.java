package pepse.world.trees;

import danogl.GameObject;
import pepse.world.Block;
import pepse.world.ChunkGenerator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Responsible for planting deterministic procedural trees (trunks, swaying leaves, and fruits)
 * across horizontal world ranges without direct coupling to Terrain or Avatar.
 */
public class Flora implements ChunkGenerator {

    private static final double TREE_PROBABILITY = 0.1;

    private final Function<Float, Float> groundHeightProvider;
    private final int seed;
    private final TreeFactory treeFactory;

    /**
     * Constructs a Flora generator.
     *
     * @param groundHeightProvider Callback returning the ground y-coordinate for a given x.
     * @param onFruitEaten         Callback invoked with energy delta when a fruit is consumed.
     * @param seed                 Global world seed for reproducible per-column randomness.
     * @param cycleLength          Duration of a full day-night cycle in seconds.
     */
    public Flora(
            Function<Float, Float> groundHeightProvider,
            Consumer<Float> onFruitEaten,
            int seed,
            float cycleLength) {
        this.groundHeightProvider = groundHeightProvider;
        this.seed = seed;
        this.treeFactory = new TreeFactory(onFruitEaten, cycleLength);
    }

    /**
     * Plants trees deterministically across all block columns covering [minX, maxX].
     *
     * @param minX Left bound of the horizontal range.
     * @param maxX Right bound of the horizontal range.
     * @return A map from layer ID to all created tree GameObjects (trunks, leaves, fruits).
     */
    public Map<Integer, List<GameObject>> createInRange(int minX, int maxX) {
        Map<Integer, List<GameObject>> objectsByLayer = new HashMap<>();
        int startX = Math.floorDiv(minX, Block.SIZE) * Block.SIZE;
        int endX = Math.floorDiv(maxX, Block.SIZE) * Block.SIZE;

        for (int x = startX; x <= endX; x += Block.SIZE) {
            Random columnRandom = new Random(Objects.hash(x, seed));
            if (columnRandom.nextDouble() < TREE_PROBABILITY) {
                float groundHeight = groundHeightProvider.apply((float) x);
                Map<Integer, List<GameObject>> treeParts =
                        treeFactory.createTree(x, groundHeight, columnRandom);
                for (Map.Entry<Integer, List<GameObject>> entry : treeParts.entrySet()) {
                    objectsByLayer
                            .computeIfAbsent(entry.getKey(), k -> new ArrayList<>())
                            .addAll(entry.getValue());
                }
            }
        }
        return objectsByLayer;
    }

    /**
     * Checks deterministically whether a tree trunk is planted at the column containing x.
     *
     * @param x Horizontal world coordinate to check.
     * @return True if the column containing x has a tree trunk.
     */
    public boolean hasTreeAt(int x) {
        int alignedX = Math.floorDiv(x, Block.SIZE) * Block.SIZE;
        Random columnRandom = new Random(Objects.hash(alignedX, seed));
        return columnRandom.nextDouble() < TREE_PROBABILITY;
    }

    @Override
    public Map<Integer, List<GameObject>> generateChunk(int minX, int maxX) {
        return createInRange(minX, maxX);
    }
}
