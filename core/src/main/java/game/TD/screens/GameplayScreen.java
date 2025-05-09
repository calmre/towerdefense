package game.TD.screens;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import game.TD.*;
import game.TD.components.PlayerComponent;
import game.TD.entities.enemies.EnemyFactory;
import game.TD.entities.projectiles.BulletFactory;
import game.TD.entities.towers.DroneFactory;
import game.TD.systems.*;
import game.TD.waves.WaveData;
import game.TD.waves.WaveLoader;
import game.TD.waves.WaveManager;

import java.util.List;

public class GameplayScreen implements Screen {
    private final Main game;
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
    private OrthogonalTiledMapRenderer mapRenderer;
    private TiledMap map;
    private TiledMapTileLayer currentVisibleLayer;
    private FreeTypeFontGenerator generator;



    public GameplayScreen(Main game) {
        this.game = game;
    }


    @Override
    public void show() {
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



        BulletSystem bulletSys = new BulletSystem();
        engine.addSystem(bulletSys);
        towerTrackingSystem = new TowerTrackingSystem();
        engine.addSystem(towerTrackingSystem);
        BulletFactory bulletFactory = new BulletFactory(engine);
        ShootingSystem shootSys = new ShootingSystem(towerTrackingSystem,bulletFactory);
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

        // Initialize UIManager

        TowerPreviewHandler towerPreviewHandler = new TowerPreviewHandler(camera,zoneManager,new TextureAtlas(Gdx.files.internal("atlas/towers.atlas")));
        towerPreviewHandler.init(engine); // pass in your Ashley engine
        EnemyFactory enemyFactory = new EnemyFactory(engine);

        SlownessAndPoisonSystem saps = new SlownessAndPoisonSystem();
        engine.addSystem(saps);
        saps.setEnemyFactory(enemyFactory);

        engine.addSystem(new EnemyHitResetSystem());

        WaypointSystem waypointSystem = new WaypointSystem();
        engine.addSystem(waypointSystem);

        waveManager = new WaveManager(engine,enemyFactory,waves,map);
        uiManager = new UIManager(engine,waveManager, towerPreviewHandler,player); // Pass the font and viewport to UIManager
        engine.addSystem(new CleanupSystem(enemyFactory));
        towerPreviewHandler.setUIManager(uiManager);

        waveManager.setUIManager(uiManager);
        bulletSys.setUiManager(uiManager);
        bulletSys.setBulletFactory(bulletFactory);
        bulletSys.setEnemyFactory(enemyFactory);
        bulletSys.setCamera(camera);
        shootSys.setEnemyFactory(enemyFactory);
        shootSys.setUIManager(uiManager);
        waypointSystem.setEnemyFactory(enemyFactory);




        multiplexer.addProcessor(uiManager.getUiStage()); // for UI buttons, scroll, etc.
        multiplexer.addProcessor(new TowerPlacementHandler(camera,zoneManager,uiManager,towerPreviewHandler,engine,player));
        multiplexer.addProcessor(new TowerSelectionHandler(camera, engine, uiManager));
        multiplexer.addProcessor(towerPreviewHandler);

        Gdx.input.setInputProcessor(multiplexer);

        engine.addSystem(new PlayerSystem(uiManager,waveManager));


        mapRenderer = new OrthogonalTiledMapRenderer(map,batch);

        MapManager mapManager = new MapManager(map);
        renderSystem = new RenderSystem(camera, batch,waveManager, mapManager, mapRenderer,towerPreviewHandler,shader);
        engine.addSystem(renderSystem);



        // Move everything from Main.create() into here.
    }

    @Override
    public void render(float delta) {

        // Clear the screen
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glClearColor(0.15f, 0.15f, 0.2f, 1f);

        // Update camera first
        camera.update();

        // Let the engine handle all rendering (including map)
        float deltaTime = Gdx.graphics.getDeltaTime();

        waveManager.update(deltaTime);
        engine.update(deltaTime);

        if(waveManager.getCurrentWave() >= waveManager.getWaveSize() && waveManager.isWaveComplete()) {
            uiManager.areYouDone();
        }


        // Update and draw UI element
        uiManager.update(deltaTime);

        // Handle enemy spawning and wave updates

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && waveManager.isWaveComplete()) {
            waveManager.startNextWave();
            uiManager.waveNo.setText("Wave : " + waveManager.getCurrentWave() + "/" + waveManager.getWaveSize());
        }

        if(uiManager.isRequestGoHome()){
            uiManager.setRequestGoHome(false);
            game.setScreen(new MainMenuScreen(game));
            dispose();
        }

        if(uiManager.isRequestRetry()){
            uiManager.setRequestRetry(false);
            game.setScreen(new GameplayScreen(game));
            dispose();
        }

        if(uiManager.startWaveButton!=null) {
            uiManager.previewWaveButton();
        }




    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        uiManager.getUiStage().getViewport().update(width, height, true); // Update UI stage as well
    }
    @Override public void pause() {
    }
    @Override public void resume() {

    }
    @Override public void hide() {

    }

    @Override
    public void dispose() {
        batch.dispose();
        renderSystem.dispose(); // Dispose RenderSystem resources
        if (map != null) map.dispose();
        if (uiManager != null) uiManager.dispose();
    }
    public UIManager getUiManager(){
        return uiManager;
    }

}
