package pepse.world;

import danogl.GameObject;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;
import pepse.GameLayers;
import pepse.utils.ColorSupplier;
import pepse.utils.NoiseGenerator;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Procedurally generates continuous Perlin-noise terrain columns and provides
 * deterministic ground height queries at any horizontal coordinate.
 */
public class Terrain implements ChunkGenerator {

    /** Tag assigned to every terrain block for collision identification. */
    public static final String GROUND_TAG = "ground";

    private static final Color BASE_GROUND_COLOR = new Color(212, 123, 74);
    private static final float INITIAL_GROUND_HEIGHT_RATIO = 2.0f / 3.0f;
    private static final int TERRAIN_DEPTH = 30;
    private static final int COLLIDABLE_SURFACE_DEPTH = 3;
    private static final int NOISE_FACTOR = Block.SIZE * 7;

    private final float groundHeightAtX0;
    private final NoiseGenerator noiseGenerator;

    /**
     * Constructs a procedural Terrain generator for the given window dimensions and seed.
     *
     * @param windowDimensions Dimensions of the game window.
     * @param seed             Seed for deterministic Perlin noise generation.
     */
    public Terrain(Vector2 windowDimensions, int seed) {
        this.groundHeightAtX0 = windowDimensions.y() * INITIAL_GROUND_HEIGHT_RATIO;
        int startPoint = Math.max(1, (int) groundHeightAtX0);
        this.noiseGenerator = new NoiseGenerator(seed, startPoint);
    }

    /**
     * Computes the grid-aligned ground surface y-coordinate at a given x-coordinate.
     *
     * @param x Horizontal world coordinate.
     * @return The y-coordinate of the top surface of the ground at x (multiple of Block.SIZE).
     */
    public float groundHeightAt(float x) {
        float noise = (float) noiseGenerator.noise(x, NOISE_FACTOR);
        float rawHeight = groundHeightAtX0 + noise;
        return (float) (Math.floor(rawHeight / Block.SIZE) * Block.SIZE);
    }

    /**
     * Creates all terrain blocks required to cover the horizontal interval [minX, maxX].
     *
     * @param minX Left bound of the range in world coordinates.
     * @param maxX Right bound of the range in world coordinates.
     * @return A list of all terrain Blocks created across [minX, maxX].
     */
    public List<Block> createInRange(int minX, int maxX) {
        List<Block> blocks = new ArrayList<>();
        int startX = Math.floorDiv(minX, Block.SIZE) * Block.SIZE;
        int endX = Math.floorDiv(maxX, Block.SIZE) * Block.SIZE;
        for (int x = startX; x <= endX; x += Block.SIZE) {
            blocks.addAll(createColumn(x));
        }
        return blocks;
    }

    /**
     * Generates a terrain chunk over [minX, maxX], separating surface blocks into the
     * collidable ground layer and deeper blocks into the non-collidable underground layer.
     *
     * @param minX Minimum x-coordinate of the chunk (inclusive).
     * @param maxX Maximum x-coordinate of the chunk (inclusive).
     * @return Map of layer IDs to generated terrain GameObjects.
     */
    @Override
    public Map<Integer, List<GameObject>> generateChunk(int minX, int maxX) {
        List<GameObject> surfaceBlocks = new ArrayList<>();
        List<GameObject> undergroundBlocks = new ArrayList<>();

        int startX = Math.floorDiv(minX, Block.SIZE) * Block.SIZE;
        int endX = Math.floorDiv(maxX, Block.SIZE) * Block.SIZE;
        for (int x = startX; x <= endX; x += Block.SIZE) {
            List<Block> column = createColumn(x);
            for (int depthIndex = 0; depthIndex < column.size(); depthIndex++) {
                if (depthIndex < COLLIDABLE_SURFACE_DEPTH) {
                    surfaceBlocks.add(column.get(depthIndex));
                } else {
                    undergroundBlocks.add(column.get(depthIndex));
                }
            }
        }

        Map<Integer, List<GameObject>> layerMap = new HashMap<>();
        layerMap.put(GameLayers.GROUND_AND_TRUNK_LAYER, surfaceBlocks);
        layerMap.put(GameLayers.UNDERGROUND_LAYER, undergroundBlocks);
        return layerMap;
    }

    private List<Block> createColumn(int x) {
        int topY = (int) groundHeightAt(x);
        List<Block> column = new ArrayList<>(TERRAIN_DEPTH);
        for (int depth = 0; depth < TERRAIN_DEPTH; depth++) {
            int y = topY + depth * Block.SIZE;
            column.add(createBlock(x, y));
        }
        return column;
    }

    private Block createBlock(int x, int y) {
        Color blockColor = ColorSupplier.approximateColor(BASE_GROUND_COLOR);
        Block block = new Block(new Vector2(x, y), new RectangleRenderable(blockColor));
        block.setTag(GROUND_TAG);
        return block;
    }
}
