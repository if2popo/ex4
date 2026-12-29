package pepse.world;

import danogl.GameObject;

import java.util.List;
import java.util.Map;

/**
 * Functional interface for procedural world generators capable of producing
 * layer-categorized GameObjects across a horizontal world chunk.
 */
@FunctionalInterface
public interface ChunkGenerator {

    /**
     * Generates all world objects belonging to the horizontal range [minX, maxX],
     * grouped by their target rendering/collision layer ID.
     *
     * @param minX Minimum x-coordinate of the chunk (inclusive).
     * @param maxX Maximum x-coordinate of the chunk (inclusive).
     * @return A map from layer ID to the list of GameObjects created in that layer.
     */
    Map<Integer, List<GameObject>> generateChunk(int minX, int maxX);
}
