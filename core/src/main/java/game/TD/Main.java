package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import game.TD.components.PlayerComponent;
import game.TD.entities.towers.DroneFactory;
import game.TD.systems.*;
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
    private TiledMapTileLayer currentVisibleLayer;


    @Override
    public void create() {
        batch = new SpriteBatch();

        map = new TmxMapLoader().load("map/map.tmx");


        InputMultiplexer multiplexer = new InputMultiplexer();


        // Setup camera and viewport
        camera = new OrthographicCamera();

        ShaderProgram.pedantic = false;
        ShaderProgram shader = new ShaderProgram(
            Gdx.files.internal("highlight.vert"),
            Gdx.files.internal("highlight.frag")
        );

        if (!shader.isCompiled()) {
            System.out.println("Shader compile error: " + shader.getLog());
        }


        int mapWidthInPixels = map.getProperties().get("width", Integer.class) * 128; // 128 is the tile width
        int mapHeightInPixels = map.getProperties().get("height", Integer.class) * 128; // 128 is the tile height

        camera.setToOrtho(false, mapWidthInPixels, mapHeightInPixels);
        camera.position.set(mapWidthInPixels / 2f, mapHeightInPixels / 2f, 0);
        viewport = new FitViewport(mapWidthInPixels, mapHeightInPixels, camera);


        // Initialize engine & systems
        engine = new Engine();
        engine.addSystem(new SlownessAndPoisonSystem());
        engine.addSystem(new EnemyHitResetSystem());
        engine.addSystem(new WaypointSystem());
        BulletSystem bulletSys = new BulletSystem();
        engine.addSystem(bulletSys);
        towerTrackingSystem = new TowerTrackingSystem();
        engine.addSystem(towerTrackingSystem);
        ShootingSystem shootSys = new ShootingSystem(towerTrackingSystem);
        engine.addSystem(shootSys);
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


        // Initialize the font (use an actual font here or load a bitmap font)
        font = new BitmapFont();

        // Initialize UIManager


        TowerPreviewHandler towerPreviewHandler = new TowerPreviewHandler(camera,zoneManager,new TextureAtlas(Gdx.files.internal("atlas/towers.atlas")));
        towerPreviewHandler.init(engine); // pass in your Ashley engine
        waveManager = new WaveManager(engine, waves,map);
        uiManager = new UIManager(engine,waveManager, font, towerPreviewHandler,player); // Pass the font and viewport to UIManager
        waveManager.setUIManager(uiManager);
        bulletSys.setUiManager(uiManager);
        shootSys.setUIManager(uiManager);


        multiplexer.addProcessor(uiManager.getUiStage()); // for UI buttons, scroll, etc.
        multiplexer.addProcessor(new TowerPlacementHandler(camera,zoneManager,uiManager,towerPreviewHandler,engine,player));
        multiplexer.addProcessor(new TowerSelectionHandler(camera, engine, uiManager));
        Gdx.input.setInputProcessor(multiplexer);

        engine.addSystem(new PlayerSystem(uiManager,waveManager));


        mapRenderer = new OrthogonalTiledMapRenderer(map,batch);

        MapManager mapManager = new MapManager(map);
        renderSystem = new RenderSystem(camera, batch,waveManager, mapManager, mapRenderer,towerPreviewHandler,shader);
        engine.addSystem(renderSystem);
    }

    @Override
    public void render() {
        // Clear the screen
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glClearColor(0.15f, 0.15f, 0.2f, 1f);

        // Update camera first
        camera.update();

        // Let the engine handle all rendering (including map)
        float deltaTime = Gdx.graphics.getDeltaTime();
        engine.update(deltaTime);

        // Update and draw UI element
        uiManager.update(deltaTime);

        // Handle enemy spawning and wave updates
        waveManager.update(deltaTime);

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && waveManager.isWaveComplete()) {
            waveManager.startNextWave();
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
