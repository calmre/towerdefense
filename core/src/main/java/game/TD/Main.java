package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import game.TD.components.DronePlacementComponent;
import game.TD.components.PlayerComponent;
import game.TD.entities.towers.DroneFactory;
import game.TD.entities.towers.TowerFactory;
import game.TD.entities.towers.TowerType;
import game.TD.systems.*;
import game.TD.targeting.TargetingMode;
import game.TD.waves.WaveData;
import game.TD.waves.WaveLoader;
import game.TD.waves.WaveManager;

import java.util.List;

public class Main extends ApplicationAdapter{
    public static final int WORLD_WIDTH = 2048;
    public static final int WORLD_HEIGHT = 1152;


    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Engine engine;
    private RenderSystem renderSystem;
    private WaveManager waveManager;
    private TowerTrackingSystem towerTrackingSystem;
    private UIManager uiManager; // UIManager to handle UI elements
    private BitmapFont font; // Font for UI elements
    private OrthogonalTiledMapRenderer mapRenderer;
    private TiledMap map;


    @Override
    public void create() {
        batch = new SpriteBatch();

        map = new TmxMapLoader().load("map/map.tmx");


        InputMultiplexer multiplexer = new InputMultiplexer();


        // Setup camera and viewport
        camera = new OrthographicCamera();

        mapRenderer = new OrthogonalTiledMapRenderer(map,batch);

        int mapWidthInPixels = map.getProperties().get("width", Integer.class) * 128; // 128 is the tile width
        int mapHeightInPixels = map.getProperties().get("height", Integer.class) * 128; // 128 is the tile height

        camera.setToOrtho(false, mapWidthInPixels, mapHeightInPixels);
        camera.position.set(mapWidthInPixels / 2f, mapHeightInPixels / 2f, 0);
        viewport = new FitViewport(mapWidthInPixels, mapHeightInPixels, camera);


        // Initialize engine & systems
        engine = new Engine();
        engine.addSystem(new SlownessSystem());
        engine.addSystem(new EnemyHitResetSystem());
        engine.addSystem(new WaypointSystem());
        engine.addSystem(new BulletSystem());
        towerTrackingSystem = new TowerTrackingSystem();
        engine.addSystem(towerTrackingSystem);
        engine.addSystem(new ShootingSystem(towerTrackingSystem));
        engine.addSystem(new BuffSystem());



        Entity player = new Entity();
        player.add(new PlayerComponent());
        engine.addEntity(player);

        //Entity tower = TowerFactory.createTower(TowerType.DEPLOYER,1,TargetingMode.FIRST,0,0);
        //engine.addEntity(tower);


        BuildZoneManager zoneManager = new BuildZoneManager(map,engine);
        DronePlacementSystem dps = new DronePlacementSystem(zoneManager);
        engine.addSystem(dps);
        engine.addSystem(new DroneMakerSystem(new DroneFactory(engine,dps),dps));


        List<WaveData> waves = WaveLoader.loadWaves("waves.json");
        waveManager = new WaveManager(engine, waves,map);

        // Initialize the font (use an actual font here or load a bitmap font)
        font = new BitmapFont();

        // Initialize UIManager


        TowerPreviewHandler towerPreviewHandler = new TowerPreviewHandler(camera,zoneManager,new TextureAtlas(Gdx.files.internal("atlas/towers.atlas")));
        towerPreviewHandler.init(engine); // pass in your Ashley engine
        uiManager = new UIManager(waveManager, font, towerPreviewHandler,player); // Pass the font and viewport to UIManager
        multiplexer.addProcessor(uiManager.getUiStage()); // for UI buttons, scroll, etc.
        multiplexer.addProcessor(new TowerPlacementHandler(camera,zoneManager,uiManager,towerPreviewHandler,engine));
        multiplexer.addProcessor(new TowerSelectionHandler(camera, engine, uiManager));
        Gdx.input.setInputProcessor(multiplexer);

        renderSystem = new RenderSystem(camera, batch, mapRenderer,towerPreviewHandler);
        engine.addSystem(renderSystem);

    }

    @Override
    public void render() {
        // Clear the screen
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        camera.update();
        batch.setProjectionMatrix(camera.combined);


        float deltaTime = Gdx.graphics.getDeltaTime();
        engine.update(deltaTime);

        // Update and draw UI element
        uiManager.update(deltaTime);

        // Handle enemy spawning and wave updates
        waveManager.update(deltaTime);

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && waveManager.isWaveComplete()) {
            waveManager.startNextWave();
            System.out.println("Starting next wave...");
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        uiManager.getUiStage().getViewport().update(width, height, true); // Update UI stage as well
    }


    @Override
    public void dispose() {
        batch.dispose();
        font.dispose(); // Dispose font to free memory
        renderSystem.dispose(); // Dispose RenderSystem resources
        if (map != null) map.dispose();
        if (uiManager != null) uiManager.dispose();
    }
}
