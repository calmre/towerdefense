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
import game.TD.entities.towers.TowerFactory;
import game.TD.entities.towers.TowerType;
import game.TD.systems.*;
import game.TD.waves.WaveData;
import game.TD.waves.WaveLoader;
import game.TD.waves.WaveManager;

import java.util.List;

public class Main extends ApplicationAdapter {
    public static final int WORLD_WIDTH = 1600;
    public static final int WORLD_HEIGHT = 900;
    private static final float centerX = WORLD_WIDTH / 2f;
    private static final float centerY = WORLD_HEIGHT / 2f;

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Engine engine;
    private RenderSystem renderSystem;
    private WaveManager waveManager;
    TowerTrackingSystem towerTrackingSystem;




    @Override
    public void create() {
        batch = new SpriteBatch();
        Texture initialMap = new Texture("map/straight.png");

        // Setup camera and viewport
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        camera.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, 0);
        camera.zoom += 0.3f;
        camera.update();

        // Initialize engine & systems
        engine = new Engine();


        engine.addSystem(new EnemySystem());
        engine.addSystem(new EnemyHitResetSystem());
        engine.addSystem(new WaypointSystem());
        engine.addSystem(new BulletSystem());
        towerTrackingSystem = new TowerTrackingSystem();
        engine.addSystem(towerTrackingSystem);
        engine.addSystem(new ShootingSystem(towerTrackingSystem));
        renderSystem = new RenderSystem(camera, batch, initialMap);
        engine.addSystem(renderSystem);

        // Create a tower
        Entity basicTower = TowerFactory.createTower(TowerType.BASIC,3, centerX, centerY + 20);
        Entity bombTower = TowerFactory.createTower(TowerType.BOMBER,1,centerX-400,centerY-120);
        Entity aoeTower = TowerFactory.createTower(TowerType.AOE,1,centerX-300,centerY+20);
        Entity sniperTower = TowerFactory.createTower(TowerType.SNIPER,1,centerX,20);
        Entity laserTower = TowerFactory.createTower(TowerType.LASER,1,centerX+100,centerY-120);
        //engine.addEntity(basicTower);
        //engine.addEntity(aoeTower);
        //engine.addEntity(sniperTower);
        //engine.addEntity(bombTower);


        List<WaveData> waves = WaveLoader.loadWaves("waves.json");

        waveManager = new WaveManager(engine,waves);
        waveManager.startNextWave();

    }


    @Override
    public void render() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        batch.setProjectionMatrix(camera.combined);

        float deltaTime = Gdx.graphics.getDeltaTime();
        engine.update(deltaTime);

        // Handle enemy spawning
        waveManager.update(deltaTime);

        // Advance waves when space is pressed
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && waveManager.isWaveComplete()) {
            waveManager.startNextWave();
            System.out.println("Starting next wave...");
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
