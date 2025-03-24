package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import game.TD.entities.enemies.EnemyFactory;
import game.TD.entities.towers.TowerFactory;
import game.TD.entities.towers.TowerType;
import com.badlogic.gdx.math.Vector2;
import game.TD.systems.*;

import java.util.Arrays;
import java.util.List;

import static game.TD.entities.enemies.EnemyType.BASIC;

public class Main extends ApplicationAdapter {
    private static final int WORLD_WIDTH = 1600;
    private static final int WORLD_HEIGHT = 900;
    private static float centerX = WORLD_WIDTH / 2f;
    private static float centerY = WORLD_HEIGHT / 2f;
    private SpriteBatch batch;
    private Texture map;
    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer shapeRenderer;
    private Engine engine;

    private RenderSystem renderSystem;
    private int wave = 1;



    @Override
    public void create() {
        batch = new SpriteBatch();
        Texture initialMap = new Texture("map/straight.png");


        // Setup camera and viewport
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        viewport.apply();
        camera.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, 0);
        camera.update();


        engine = new Engine();
        engine.addSystem(new ShootingSystem());
        engine.addSystem(new BulletSystem());
        engine.addSystem(new EnemySystem());
        engine.addSystem(new WaypointSystem());




        renderSystem = new RenderSystem(camera, batch, initialMap);
        engine.addSystem(renderSystem);

        // Create and add entities to Ashley engine

        List<Vector2> path = Arrays.asList(
            new Vector2(100, 400),  // Start
            new Vector2(500, 400),  // Move right
            new Vector2(500, 700),  // Move up
            new Vector2(900, 700),  // Move right
            new Vector2(1300, 500)  // Move down & exit
        );

        List<Vector2> straight = Arrays.asList(
            new Vector2(5,centerY-40),  // Start
            new Vector2(1500, centerY-40)  // Move down & exit
        );



        Entity basicTower = TowerFactory.createTower(TowerType.BASIC, centerX, centerY+10);
        engine.addEntity(basicTower);

        spawnEnemies(straight);

        shapeRenderer = new ShapeRenderer();


    }

    private void spawnEnemies(List<Vector2> path) {
        for (int i = 0; i < 5; i++) { // Spawns 5 enemies
            Entity enemy = EnemyFactory.createBasicEnemy(BASIC, 5, centerY-40, path);
            engine.addEntity(enemy);
        }
    }

    private void nextWave() {
        wave++;
        String newMapPath = "map/straight_wave_" + wave + ".png";  // Example file naming
        if (Gdx.files.internal(newMapPath).exists()) {  // Ensure file exists
            renderSystem.updateMap(new Texture(newMapPath));
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        batch.setProjectionMatrix(camera.combined);

        float deltaTime = Gdx.graphics.getDeltaTime();
        engine.update(deltaTime);

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.SPACE)) {
            nextWave();
        }

    }

}
