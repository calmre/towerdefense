package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.EnemyComponent;
import game.TD.components.PositionComponent;
import game.TD.entities.enemies.EnemyFactory;
import game.TD.entities.enemies.EnemyType;
import game.TD.entities.towers.TowerFactory;
import game.TD.entities.towers.TowerType;
import game.TD.systems.*;
import game.TD.waves.Wave;
import game.TD.waves.WaveManager;

import java.util.Arrays;
import java.util.List;

public class Main extends ApplicationAdapter {
    private static final int WORLD_WIDTH = 1600;
    private static final int WORLD_HEIGHT = 900;
    private static final float centerX = WORLD_WIDTH / 2f;
    private static final float centerY = WORLD_HEIGHT / 2f;

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Engine engine;
    private RenderSystem renderSystem;

    private WaveManager waveManager;
    private float spawnTimer = 0f;

    private List<Vector2> path = Arrays.asList(
        new Vector2(5, centerY - 40),
        new Vector2(1500, centerY - 40)
    );

    @Override
    public void create() {
        batch = new SpriteBatch();
        Texture initialMap = new Texture("map/straight.png");

        // Setup camera and viewport
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        camera.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, 0);
        camera.update();

        // Initialize engine & systems
        engine = new Engine();
        engine.addSystem(new ShootingSystem());
        engine.addSystem(new BulletSystem());
        engine.addSystem(new EnemySystem());
        engine.addSystem(new WaypointSystem());

        renderSystem = new RenderSystem(camera, batch, initialMap);
        engine.addSystem(renderSystem);

        // Create a tower
        Entity basicTower = TowerFactory.createTower(TowerType.BASIC, centerX, centerY + 10);
        engine.addEntity(basicTower);

        // Initialize waves
        waveManager = new WaveManager();
        waveManager.startNextWave(); // Start the first wave

        System.out.println("Game started with waves loaded.");
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        batch.setProjectionMatrix(camera.combined);

        float deltaTime = Gdx.graphics.getDeltaTime();
        engine.update(deltaTime);

        // Handle enemy spawning
        spawnWaveEnemies(deltaTime);

        // Advance waves when all enemies are gone AND space is pressed
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && isWaveComplete()) {
            waveManager.startNextWave();
            System.out.println("Starting next wave...");
        }
    }

    private void spawnWaveEnemies(float deltaTime) {
        Wave currentWave = waveManager.getCurrentWave();
        if (currentWave == null) return;

        // Check if it's time to spawn an enemy
        if (waveManager.shouldSpawnEnemy(deltaTime)) {
            Entity enemy = EnemyFactory.createEnemy(
                currentWave.enemyType,
                path.get(0).x, path.get(0).y,
                path
            );
            engine.addEntity(enemy);
            System.out.println("Spawned enemy for wave " + currentWave.waveNumber);
        }
    }

    private boolean isWaveComplete() {
        int enemyCount = 0;

        for (Entity entity : engine.getEntities()) {
            if (entity.getComponent(EnemyComponent.class) != null) { // Ensure it's an enemy
                enemyCount++;
            }
        }

        return enemyCount == 0; // Only true if no enemies remain
    }


    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
