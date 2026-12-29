package pepse;

import danogl.GameManager;
import danogl.GameObject;
import danogl.gui.ImageReader;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
import danogl.gui.rendering.Camera;
import danogl.util.Vector2;
import pepse.world.Block;
import pepse.world.InfiniteWorldManager;
import pepse.world.Sky;
import pepse.world.Terrain;
import pepse.world.avatar.Avatar;
import pepse.world.avatar.EnergyManager;
import pepse.world.daynight.Night;
import pepse.world.daynight.Sun;
import pepse.world.daynight.SunHalo;
import pepse.world.trees.Flora;
import pepse.world.ui.EnergyDisplay;

import java.util.List;
import java.util.Random;

/**
 * Main entry point and orchestrator for the PEPSE procedural environment simulator.
 * Initializes all world subsystems, configures layer collisions and camera tracking,
 * and drives infinite world chunk loading as the avatar explores.
 */
public class PepseGameManager extends GameManager {

    private static final float DAY_CYCLE_LENGTH = 30f;
    private static final int CHUNK_WIDTH = Block.SIZE * 10;
    private static final float HALF_FACTOR = 0.5f;
    private static final int MAX_SPAWN_SEARCH_RADIUS = 50;
    private static final Vector2 ENERGY_UI_POSITION = new Vector2(15f, 15f);
    private static final Vector2 ENERGY_UI_DIMENSIONS = new Vector2(100f, 40f);

    private InfiniteWorldManager infiniteWorldManager;

    /**
     * Launches the PEPSE simulation application.
     *
     * @param args Command-line arguments (unused).
     */
    public static void main(String[] args) {
        new PepseGameManager().run();
    }

    /**
     * Initializes the sky, day-night cycle, procedural terrain, flora, avatar, camera,
     * energy UI, collision matrix, and infinite world chunk manager.
     *
     * @param imageReader      Reader for loading image resources.
     * @param soundReader      Reader for loading sound resources.
     * @param inputListener    Listener for reading keyboard/mouse user input.
     * @param windowController Controller providing window dimensions and settings.
     */
    @Override
    public void initializeGame(
            ImageReader imageReader,
            SoundReader soundReader,
            UserInputListener inputListener,
            WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);

        Vector2 windowDimensions = windowController.getWindowDimensions();
        int seed = new Random().nextInt();

        initializeAtmosphere(windowDimensions);

        Terrain terrain = new Terrain(windowDimensions, seed);
        Avatar avatar = new Avatar(Vector2.ZERO, inputListener, imageReader);
        Flora flora = new Flora(
                terrain::groundHeightAt,
                avatar::addEnergy,
                seed,
                DAY_CYCLE_LENGTH);

        Vector2 spawnPosition = findSafeSpawnPosition(windowDimensions, terrain, flora);
        avatar.setTopLeftCorner(spawnPosition);
        gameObjects().addGameObject(avatar, GameLayers.AVATAR_LAYER);

        initializeEnergyDisplay(avatar);
        initializeCamera(avatar, windowDimensions);
        configureLayerCollisions();

        this.infiniteWorldManager = new InfiniteWorldManager(
                List.of(terrain, flora),
                () -> avatar.getCenter().x(),
                gameObjects()::addGameObject,
                gameObjects()::removeGameObject,
                CHUNK_WIDTH,
                windowDimensions.x());
        this.infiniteWorldManager.update();
    }

    /**
     * Advances simulation state and updates loaded world chunks around the avatar.
     *
     * @param deltaTime Time elapsed since the previous frame in seconds.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (infiniteWorldManager != null) {
            infiniteWorldManager.update();
        }
    }

    private void initializeAtmosphere(Vector2 windowDimensions) {
        GameObject sky = Sky.create(windowDimensions);
        gameObjects().addGameObject(sky, GameLayers.SKY_LAYER);

        GameObject sun = Sun.create(windowDimensions, DAY_CYCLE_LENGTH);
        GameObject sunHalo = SunHalo.create(sun);
        gameObjects().addGameObject(sunHalo, GameLayers.HALO_LAYER);
        gameObjects().addGameObject(sun, GameLayers.SUN_LAYER);

        GameObject night = Night.create(windowDimensions, DAY_CYCLE_LENGTH);
        gameObjects().addGameObject(night, GameLayers.NIGHT_LAYER);
    }

    private void initializeEnergyDisplay(Avatar avatar) {
        EnergyDisplay energyDisplay = new EnergyDisplay(
                ENERGY_UI_POSITION,
                ENERGY_UI_DIMENSIONS,
                EnergyManager.MAX_ENERGY);
        avatar.addEnergyObserver(energyDisplay::updateEnergy);
        gameObjects().addGameObject(energyDisplay, GameLayers.UI_LAYER);
    }

    private void initializeCamera(Avatar avatar, Vector2 windowDimensions) {
        Vector2 cameraOffset = windowDimensions.mult(HALF_FACTOR).subtract(avatar.getCenter());
        setCamera(new Camera(avatar, cameraOffset, windowDimensions, windowDimensions));
    }

    private void configureLayerCollisions() {
        gameObjects().layers().shouldLayersCollide(
                GameLayers.AVATAR_LAYER, GameLayers.AVATAR_LAYER, false);
        gameObjects().layers().shouldLayersCollide(
                GameLayers.AVATAR_LAYER, GameLayers.GROUND_AND_TRUNK_LAYER, true);
        gameObjects().layers().shouldLayersCollide(
                GameLayers.AVATAR_LAYER, GameLayers.FRUIT_LAYER, true);
    }

    private static Vector2 findSafeSpawnPosition(
            Vector2 windowDimensions,
            Terrain terrain,
            Flora flora) {
        int centerColumn = Math.floorDiv(
                (int) (windowDimensions.x() * HALF_FACTOR),
                Block.SIZE) * Block.SIZE;

        int chosenColumn = centerColumn;
        for (int radius = 0; radius <= MAX_SPAWN_SEARCH_RADIUS; radius++) {
            int rightCandidate = centerColumn + radius * Block.SIZE;
            if (isTwoColumnClear(flora, rightCandidate)) {
                chosenColumn = rightCandidate;
                break;
            }
            int leftCandidate = centerColumn - radius * Block.SIZE;
            if (isTwoColumnClear(flora, leftCandidate)) {
                chosenColumn = leftCandidate;
                break;
            }
        }

        float spawnX = chosenColumn + (2f * Block.SIZE - Avatar.SIZE) * HALF_FACTOR;
        float highestGroundY = Math.min(
                terrain.groundHeightAt(chosenColumn),
                terrain.groundHeightAt(chosenColumn + Block.SIZE));
        return new Vector2(spawnX, highestGroundY - Avatar.SIZE);
    }

    private static boolean isTwoColumnClear(Flora flora, int leftColumnX) {
        return !flora.hasTreeAt(leftColumnX)
                && !flora.hasTreeAt(leftColumnX + Block.SIZE);
    }
}
