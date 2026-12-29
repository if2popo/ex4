package pepse.world;

import danogl.GameObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * Dynamically loads and unloads horizontal world chunks around the avatar so the world
 * expands infinitely while keeping active GameObject counts bounded.
 */
public class InfiniteWorldManager {

    private final int chunkSize;
    private final int activeRadiusInChunks;
    private final List<ChunkGenerator> generators;
    private final Supplier<Float> avatarXProvider;
    private final BiConsumer<GameObject, Integer> addObjectCallback;
    private final BiConsumer<GameObject, Integer> removeObjectCallback;
    private final Map<Integer, Map<Integer, List<GameObject>>> activeChunks;

    /**
     * Constructs an InfiniteWorldManager.
     *
     * @param generators           Chunk generators (e.g., terrain, flora) to run per chunk.
     * @param avatarXProvider      Callback supplying the avatar's current world x-coordinate.
     * @param addObjectCallback    Callback for adding a GameObject to a specified layer.
     * @param removeObjectCallback Callback for removing a GameObject from a specified layer.
     * @param chunkSize            Width of a single chunk in pixels (aligned to Block.SIZE).
     * @param windowWidth          Window width in pixels, used to size the active buffer.
     */
    public InfiniteWorldManager(
            List<ChunkGenerator> generators,
            Supplier<Float> avatarXProvider,
            BiConsumer<GameObject, Integer> addObjectCallback,
            BiConsumer<GameObject, Integer> removeObjectCallback,
            int chunkSize,
            float windowWidth) {
        int alignedChunkSize = Math.max(
                Block.SIZE,
                (chunkSize / Block.SIZE) * Block.SIZE);
        this.chunkSize = alignedChunkSize;
        int visibleChunks = (int) Math.ceil(windowWidth / alignedChunkSize);
        this.activeRadiusInChunks = Math.max(2, visibleChunks + 1);
        this.generators = new ArrayList<>(generators);
        this.avatarXProvider = avatarXProvider;
        this.addObjectCallback = addObjectCallback;
        this.removeObjectCallback = removeObjectCallback;
        this.activeChunks = new HashMap<>();
    }

    /**
     * Ensures all chunks within the active radius around the avatar are loaded,
     * and unloads any chunks that have fallen outside the active radius.
     */
    public void update() {
        int currentChunk = Math.floorDiv((int) Math.floor(avatarXProvider.get()), chunkSize);
        int minChunk = currentChunk - activeRadiusInChunks;
        int maxChunk = currentChunk + activeRadiusInChunks;

        Set<Integer> chunksToUnload = new HashSet<>();
        for (Integer loadedChunkIdx : activeChunks.keySet()) {
            if (loadedChunkIdx < minChunk || loadedChunkIdx > maxChunk) {
                chunksToUnload.add(loadedChunkIdx);
            }
        }
        for (Integer chunkIdx : chunksToUnload) {
            unloadChunk(chunkIdx);
        }

        for (int chunkIdx = minChunk; chunkIdx <= maxChunk; chunkIdx++) {
            if (!activeChunks.containsKey(chunkIdx)) {
                loadChunk(chunkIdx);
            }
        }
    }

    private void loadChunk(int chunkIdx) {
        int minX = chunkIdx * chunkSize;
        int maxX = (chunkIdx + 1) * chunkSize - Block.SIZE;
        Map<Integer, List<GameObject>> chunkObjectsByLayer = new HashMap<>();

        for (ChunkGenerator generator : generators) {
            Map<Integer, List<GameObject>> generated = generator.generateChunk(minX, maxX);
            for (Map.Entry<Integer, List<GameObject>> entry : generated.entrySet()) {
                int layer = entry.getKey();
                List<GameObject> objects = entry.getValue();
                chunkObjectsByLayer
                        .computeIfAbsent(layer, k -> new ArrayList<>())
                        .addAll(objects);
                for (GameObject obj : objects) {
                    addObjectCallback.accept(obj, layer);
                }
            }
        }
        activeChunks.put(chunkIdx, chunkObjectsByLayer);
    }

    private void unloadChunk(int chunkIdx) {
        Map<Integer, List<GameObject>> chunkObjectsByLayer = activeChunks.remove(chunkIdx);
        if (chunkObjectsByLayer == null) {
            return;
        }
        for (Map.Entry<Integer, List<GameObject>> entry : chunkObjectsByLayer.entrySet()) {
            int layer = entry.getKey();
            for (GameObject obj : entry.getValue()) {
                removeObjectCallback.accept(obj, layer);
            }
        }
    }
}
