package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import game.TD.actors.FloatingText;
import game.TD.components.*;
import game.TD.dialogs.EnemyInfoDialog;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;
import game.TD.event.TowerSellEvent;
import game.TD.screens.MainMenuScreen;
import game.TD.systems.PlayerSystem;
import game.TD.systems.RenderSystem;
import game.TD.targeting.TargetingMode;
import game.TD.waves.WaveManager;

public class UIManager {
    private final Engine engine; // Add at the top
    private Image dim;
    private Stage uiStage;
    private WaveManager waveManager;
    private Skin skin,settingSkin,iconSkin;
    private TowerPreviewHandler towerPreviewHandler;
    private ImmutableArray<Entity> towers;

    private TextButton targetingModeButton;
    private TextButton sellButton;
    private TowerType towerType;
    public Table left;
    public Table leftContainer;
    public Label goldLabel;
    public Label healthLabel;
    private Entity playerEntity;
    private Table playerStats;
    //RIGHT PANEL
    private Table rightPanel;
    private ScrollPane towerScrollPane;
    private Label towerNameLabel;
    private Label levelLabel;
    private Table waveTable;
    //LOWER RIGHT PANEL
    private TextButton upgradeButton;
    private Button pauseButton,iconButton;
    private PlayerComponent pc;

    private Entity currentlySelectedTower;
    private boolean winDialogShown = false;
    private boolean goToInfoScreen = false;

    public Label waveNo;
    public TextButton startWaveButton;
    public BitmapFont smallFont,bigFont;

    private Label previewHintLabel;
    private Image previewHintImage;


    public UIManager(Engine engine,WaveManager waveManager, TowerPreviewHandler towerPreviewHandler, Entity playerEntity) {
        this.engine = engine;
        this.waveManager = waveManager;
        this.uiStage = new Stage(new ScreenViewport());

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/ThaleahFat.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();

        FreeTypeFontGenerator.FreeTypeFontParameter small = new FreeTypeFontGenerator.FreeTypeFontParameter();
        small.size = 14;

        FreeTypeFontGenerator.FreeTypeFontParameter medium = new FreeTypeFontGenerator.FreeTypeFontParameter();
        medium.size = 20;
        medium.borderWidth = 1f;
        medium.borderColor = Color.BLACK;

        FreeTypeFontGenerator.FreeTypeFontParameter large = new FreeTypeFontGenerator.FreeTypeFontParameter();
        large.size = 30;
        large.borderWidth = 1f;
        large.borderColor = Color.BLACK;

        this.smallFont = generator.generateFont(medium);
        this.bigFont = generator.generateFont(large);

        this.towerPreviewHandler = towerPreviewHandler;
        this.playerEntity = playerEntity;

        loadSkin();
        createUI();
    }

    private void loadSkin() {
        skin = new Skin(Gdx.files.internal("uiskin.json"), new TextureAtlas(Gdx.files.internal("uiskin.atlas")));
        settingSkin = new Skin (Gdx.files.internal("ui/settingButton.json"));
        iconSkin = new Skin (Gdx.files.internal("ui/iconButton.json"));
    }

    public boolean requestInfo = false;


    private void createUI() {
        TextButton.TextButtonStyle defaultStyle = new TextButton.TextButtonStyle();
        defaultStyle.font = smallFont;
        defaultStyle.up = skin.getDrawable("default-round");
        defaultStyle.down = skin.getDrawable("default-round");

        TextButton.TextButtonStyle upgradeStyle = new TextButton.TextButtonStyle();
        upgradeStyle.font = smallFont;
        upgradeStyle.up = skin.getDrawable("default-round");
        upgradeStyle.down = skin.getDrawable("default-round");



        // LEFT CONTAINER START
        left = new Table();
        left.setFillParent(true); // Add this line
        left.top().left().pad(10);
        left.setTransform(false);

        playerStats = new Table();
        playerStats.pad(10);

        leftContainer = new Table();
        leftContainer.pad(10);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = this.bigFont;

        goldLabel = new Label(null, labelStyle);
        healthLabel = new Label(null, labelStyle);

        pc = playerEntity.getComponent(PlayerComponent.class);

        goldLabel.setText("Gold: " + pc.playerGold);
        healthLabel.setText("HP: " + pc.playerHealth);

        Label.LabelStyle towerStyle = new Label.LabelStyle();
        towerStyle.font = this.smallFont;

        upgradeButton = new TextButton("Upgrade", upgradeStyle);
        towerNameLabel = new Label(null, towerStyle);

        levelLabel = new Label(null, towerStyle);
        targetingModeButton = new TextButton(null, defaultStyle);
        sellButton = new TextButton("Sell Tower", defaultStyle);

        playerStats.add(goldLabel).width(180).height(60).padLeft(30);
        playerStats.add(healthLabel).width(180).height(60).padLeft(30);
        playerStats.setVisible(true);


        leftContainer.add(towerNameLabel).width(180).height(60).padTop(2);
        leftContainer.row();
        leftContainer.add(levelLabel).width(180).height(60).padTop(2);
        leftContainer.row();
        leftContainer.add(upgradeButton).width(180).height(60).padTop(2);
        leftContainer.row();
        leftContainer.add(targetingModeButton).width(180).height(60).padTop(2);
        leftContainer.row();
        leftContainer.add(sellButton).width(180).height(60).padTop(2);

        leftContainer.setVisible(false);

        leftContainer.setBackground(skin.getDrawable("default-rect"));
        left.add(playerStats).width(400).height(80);
        left.row();
        left.add(leftContainer).left().width(200).height(350);


        uiStage.addActor(left);


        // Bottom Right Button Container
        Table bottomRight = new Table();
        bottomRight.setFillParent(true);
        bottomRight.bottom().right().pad(20);


        // Right Panel START
        rightPanel = new Table();
        rightPanel.top().right().pad(10);
        rightPanel.setFillParent(true);

        Table pauseTable = new Table();
        pauseButton = new Button(settingSkin);
        iconButton = new Button(iconSkin);

        iconButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                pauseGame(); // Pause systems
                EnemyInfoDialog infoDialog = new EnemyInfoDialog(UIManager.this);
                uiStage.addActor(infoDialog);
                infoDialog.show(uiStage);
            }
        });


        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showPauseDialog();
            }
        });

        pauseTable.add(pauseButton).width(50).height(50).padRight(30);
        pauseTable.add(iconButton).width(50).height(50).padRight(30);


        waveTable = new Table();

        Label.LabelStyle waveStyle = new Label.LabelStyle();
        waveStyle.font = this.smallFont;

        waveNo = new Label(null, waveStyle);
        waveNo.setText("Wave : "+(waveManager.getCurrentWave()+1)+"/"+waveManager.getWaveSize());

        waveTable.add(waveNo).width(100).height(50).padRight(5);


        TextButton.TextButtonStyle towerBoxStyle = new TextButton.TextButtonStyle();
        towerBoxStyle.font = smallFont;
        towerBoxStyle.up = skin.getDrawable("default-round");
        towerBoxStyle.down = skin.getDrawable("default-round");

        Table boxContainer = new Table();
        boxContainer.left().top();

        String[] towerTypes = {"Basic", "Bomber", "AOE", "Sniper", "Laser", "Slow", "Deployer", "Buff"};
        int[] price = {450, 600, 500, 900, 750, 450, 1000, 1500};

        for (int i = 0; i < towerTypes.length; i++) {
            final int index = i;
            final String towerTypeString = towerTypes[i];
            String nameAndPrice = towerTypeString + "\n" + price[i];

            TextButton button = new TextButton(nameAndPrice, towerBoxStyle);
            button.getLabel().setFontScale(1f);
            button.pad(0);

            // -------- Listener only added ONCE here --------
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    PlayerComponent currentPc = playerEntity.getComponent(PlayerComponent.class);
                    if (currentPc.playerGold >= price[index]) {
                        TowerType towerType = TowerType.valueOf(towerTypeString.toUpperCase());
                        towerPreviewHandler.setTowerType(towerType);
                        UIManager.this.towerType = towerType;
                    } else {
                        Vector2 buttonPos = button.localToStageCoordinates(new Vector2(-button.getWidth() / 2, -button.getHeight() / 2));
                        showFloatingText("Cannot afford tower!",
                            new Vector2(
                                buttonPos.x + button.getWidth() / 2,
                                buttonPos.y + button.getHeight()
                            ), Color.RED);
                    }
                }
            });

            // Save button for future updates
            towerButtons.add(button);

            boxContainer.add(button).left().width(100).height(100).pad(5).row();
        }

        towerScrollPane = new ScrollPane(boxContainer, skin);
        towerScrollPane.setScrollingDisabled(true, false);
        towerScrollPane.setFadeScrollBars(false);
        towerScrollPane.setScrollbarsOnTop(true);
        towerScrollPane.setForceScroll(false, true);

        uiStage.setScrollFocus(towerScrollPane);

        rightPanel.clearChildren();
        rightPanel.add(pauseTable);
        rightPanel.row();
        rightPanel.add(waveTable);
        rightPanel.row();
        rightPanel.add(towerScrollPane).width(130).height(600).top().right();

        previewTowerBoxes(pc);

        uiStage.addActor(rightPanel);
        //Right Panel END

        TextButton.TextButtonStyle waveButtonStyle = new TextButton.TextButtonStyle();
        waveButtonStyle.font = smallFont;
        waveButtonStyle.up = skin.getDrawable("default-round");
        waveButtonStyle.down = skin.getDrawable("default-round");

        startWaveButton = new TextButton("Start Wave", waveButtonStyle);
        previewWaveButton();

        bottomRight.add(startWaveButton).width(200).height(80);
        uiStage.addActor(bottomRight);


        // Load your ESC button texture
        Texture escTexture = new Texture(Gdx.files.internal("keys/esc.png")); // Use your actual path
        Image escImage = new Image(escTexture);
        escImage.setSize(200, 200); // or whatever size looks good

        Label.LabelStyle hintStyle = new Label.LabelStyle();
        hintStyle.font = smallFont;


        Label previewHint = new Label("Deselect tower", hintStyle);
        previewHint.setColor(Color.WHITE);
        previewHint.setVisible(false); // hidden by default

// Place them in a row inside a table
        Table hintTable = new Table();
        hintTable.bottom().left().pad(10);
        hintTable.setFillParent(true);
        hintTable.add(escImage).size(50,50).padRight(5);
        hintTable.add(previewHint);

        uiStage.addActor(hintTable);

        previewHint.setVisible(false);
        escImage.setVisible(false); // Hide the image too

        this.previewHintLabel = previewHint;
        this.previewHintImage = escImage;

    }

    public void previewWaveButton(){
        if(startWaveButton == null) return;
        startWaveButton.clearListeners();

        if (!waveManager.isWaveComplete()) {
            startWaveButton.getLabel().setColor(Color.GRAY);
            startWaveButton.setDisabled(true);
        } else {
            startWaveButton.getLabel().setColor(Color.WHITE);
            startWaveButton.setDisabled(false);
        }

        startWaveButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (waveManager.isWaveComplete()) {
                    waveManager.startNextWave();
                    waveNo.setText("Wave : " + waveManager.getCurrentWave() + "/" + waveManager.getWaveSize());
                }
            }
        });
    }

    private Array<TextButton> towerButtons = new Array<>();

    public void previewTowerBoxes(PlayerComponent pc){

        int[] price = {450, 600, 500, 900, 750, 450, 1000, 1500};
        for (int i = 0; i < towerButtons.size; i++) {
            TextButton button = towerButtons.get(i);
            boolean canAfford = pc.playerGold >= price[i];
            button.getLabel().setColor(canAfford ? Color.WHITE : Color.GRAY);  // <--- IMPORTANT

        }

    }
    private boolean requestGoHome = false;
    private boolean isPaused = false;

    public void showPauseDialog(){
        isPaused = true;
        pauseGame();

        Dialog pauseDialog = new Dialog("Game Paused", skin) {
            @Override
            protected void result(Object object) {
                if (object.equals("home")) {
                    requestGoHome = true;
                } else if (object.equals("continue")) {
                    isPaused = false; // Resume game logic
                    resumeGame();
                }
            }
        };

        dim = new Image(new TextureRegionDrawable(new TextureRegion(
            new Texture(Gdx.files.internal("ui/util/black.jpg"))))); // a 1x1 black texture

        dim.setSize(uiStage.getWidth(), uiStage.getHeight());
        dim.setColor(0, 0, 0, 0.5f); // 50% transparent black

        uiStage.addActor(dim);
        uiStage.addActor(pauseDialog);

        pauseDialog.getContentTable().pad(20); // Add padding inside the dialog
        pauseDialog.setSize(600, 400); // Make the dialog bigger
        pauseDialog.setMovable(false); // Optional: don't let user drag it


        pauseDialog.text("What would you like to do?");

        pauseDialog.button("Go Home", "home");
        pauseDialog.button("Continue", "continue");

        pauseDialog.show(uiStage); // stage = your UI Stage
    }
    public boolean requestRetry = false;

    public void showWinDialog(){
        winDialogShown = true;
        isPaused = true;
        pauseGame();

        Dialog winDialog = new Dialog("YOU WIN!!", skin) {
            @Override
            protected void result(Object object) {
                if (object.equals("home")) {
                    requestGoHome = true;
                }else if(object.equals("retry")){
                    requestRetry = true;
                }
            }
        };
        if (dim == null) {
            dim = new Image(new TextureRegionDrawable(new TextureRegion(
                new Texture(Gdx.files.internal("ui/util/black.jpg"))))); // a 1x1 black texture

            dim.setSize(uiStage.getWidth(), uiStage.getHeight());
            dim.setColor(0, 0, 0, 0.5f); // 50% transparent black
        }

        uiStage.addActor(dim);
        uiStage.addActor(winDialog);

        winDialog.getContentTable().pad(20); // Add padding inside the dialog
        winDialog.setSize(600, 400); // Make the dialog bigger
        winDialog.setMovable(false); // Optional: don't let user drag it

        winDialog.text("EDI IKAW NA!!");

        winDialog.button("Go Home", "home");
        winDialog.button("Retry","retry");

        winDialog.show(uiStage); // stage = your UI Stage
        Gdx.input.setInputProcessor(uiStage);
    }

    public void deathScreen(){
        isPaused = true;
        pauseGame();

        Dialog deathDialog = new Dialog("You Lose!", skin) {
            @Override
            protected void result(Object object) {
                if (object.equals("home")) {
                    requestGoHome = true;
                } else if (object.equals("retry")) {
                    requestRetry = true;
                }
            }
        };

        if (dim == null) {
            dim = new Image(new TextureRegionDrawable(new TextureRegion(
                new Texture(Gdx.files.internal("ui/util/black.jpg"))))); // a 1x1 black texture

            dim.setSize(uiStage.getWidth(), uiStage.getHeight());
            dim.setColor(0, 0, 0, 0.5f); // 50% transparent black
        }
        uiStage.addActor(dim);
        uiStage.addActor(deathDialog);

        deathDialog.getContentTable().pad(20); // Add padding inside the dialog
        deathDialog.setSize(600, 400); // Make the dialog bigger
        deathDialog.setMovable(false); // Optional: don't let user drag it



        deathDialog.text("You lose, would you like to try again?");

        deathDialog.button("Go Home", "home");
        deathDialog.button("Retry?", "retry");

        deathDialog.show(uiStage); // stage = your UI Stage

    }

    public void pauseGame() {

        for (EntitySystem system : engine.getSystems()) {
            if (!(system instanceof RenderSystem)) {
                system.setProcessing(false);
            }
        }
    }

    public void resumeGame() {
        for (EntitySystem system : engine.getSystems()) {
            if (!(system instanceof RenderSystem)) {
                system.setProcessing(true);
            }
        }
        if(dim != null){
            dim.remove();
        }
    }


    public boolean isRequestGoHome() {
        return requestGoHome;
    }
    public boolean isRequestRetry(){
        return requestRetry;
    }
    public void setRequestRetry(boolean state){
        this.requestRetry = state;
    }
    public boolean isGamePaused(){
        return isPaused;
    }
    public void tryPause(boolean pauseState){
        if(pauseState = true){
            this.isPaused = pauseState;
        }
    }


    public void update(float deltaTime) {
        uiStage.act(deltaTime);
        uiStage.draw();
    }

    public Stage getUiStage() {
        return uiStage;
    }

    public void dispose() {
        if (uiStage != null) {
            uiStage.dispose();
        }
        if (skin != null) {
            skin.dispose();
        }
    }
    public void showUpgradeButton(){
        if (currentlySelectedTower==null)return;

        Entity tower = currentlySelectedTower;

        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        PlayerComponent pc = playerEntity.getComponent(PlayerComponent.class);
        int currentLevel = towerComp.level;
        TowerType type = towerComp.type;

        TowerStats nextStats = TowerUpgradeTable.getStats(type, currentLevel + 1);

        TextButton.TextButtonStyle upgradeStyle = upgradeButton.getStyle();

        upgradeStyle.fontColor = Color.WHITE;
        upgradeButton.setDisabled(false);
        upgradeButton.clearListeners();

        boolean hasNextLevel =  nextStats != null;
        boolean canAfford = false;
        if(nextStats != null){
            canAfford = pc.playerGold >= nextStats.price;
            upgradeButton.setText("Upgrade : "+nextStats.price);
        }else{
            upgradeButton.setText("Upgrade : MAX");
        }
        if (hasNextLevel && canAfford) {
            upgradeButton.addListener(new ClickListener() {
                public void clicked(InputEvent event, float x, float y) {
                    pc.playerGold -= nextStats.price;
                    upgradeTower(tower);
                    showUpgradeButton();
                    showTowerStats(tower);
                    previewTowerBoxes(pc);
                    updatePlayerGold(pc.playerGold);
                    levelLabel.setText("Level: "+towerComp.level);
                }
            });
        } else {
            upgradeButton.getStyle().fontColor = Color.GRAY;
            upgradeButton.setDisabled(true);
        }
    }

    public void showTowerStats(Entity tower) {
        leftContainer.setVisible(true);

        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        int sellPrice = towerComp.stats.price/ 2;

        levelLabel.setText("Level: "+towerComp.level);
        towerNameLabel.setText("Tower: "+ towerComp.type.toString());

        targetingModeButton.setText("Mode: " + towerComp.targetingMode.name());
        targetingModeButton.clearListeners();
        targetingModeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                towerComp.targetingMode = towerComp.targetingMode.next();
                targetingModeButton.setText("Mode: " + towerComp.targetingMode.name());
            }
        });

        sellButton.clearListeners();
        sellButton.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y){

                PlayerSystem playerSys = engine.getSystem(PlayerSystem.class);
                if(playerSys != null){
                    playerSys.onTowerSell(new TowerSellEvent(sellPrice));
                }
                engine.removeEntity(tower);
                if(tower.getComponent(TowerComponent.class).type == TowerType.DEPLOYER){
                    DroneMakerComponent dmc = tower.getComponent(DroneMakerComponent.class);
                    for(Entity drone : dmc.activeDrones){
                        engine.removeEntity(drone);
                    }
                }
                leftContainer.setVisible(false);
                previewTowerBoxes(pc);

            }


        });
    }

    public void showFloatingText(String message, Vector2 position, Color color) {
        FloatingText text = new FloatingText(
            message,
            smallFont,
            color,
            position
        );
        uiStage.addActor(text);
    }

    private void upgradeTower(Entity tower) {
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        int nextLevel = towerComp.level + 1;

        towerComp.level = nextLevel;
        // No need to set stats here — BuffSystem will handle it in the next frame.

        if (towerComp.type == TowerType.DEPLOYER) {
            updateDroneRanges(tower);
        }
    }


    public void updateDroneRanges(Entity tower) {
        DroneMakerComponent dmc = tower.getComponent(DroneMakerComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        TowerStats stats = TowerUpgradeTable.getStats(towerComp.type, towerComp.level);
        for (Entity drone : dmc.activeDrones) {
            if (drone != null) {
                ShapeComponent shape = drone.getComponent(ShapeComponent.class);
                if (shape != null) {
                    shape.radius = (float)(stats.range * 0.8);
                }
            }
        }
    }

    public void updatePlayerGold(int gold) {
        if (goldLabel != null) {
            goldLabel.setText("Gold: " + gold);
        }
    }
    public void updatePlayerHealth(int health) {
        if (healthLabel != null) {
            healthLabel.setText("Health: " + health);
        }
    }

    private TargetingMode getNextTargetingStrategy(TargetingMode current) {
        TargetingMode[] all = TargetingMode.values();
        int index = (current.ordinal() + 1) % all.length;
        return all[index];
    }

    public void clearSelectedTowerType() {
        towerType = null;  // Clear the selected tower type
    }

    public TowerType getSelectedTowerType() {
        return towerType;  // Return the current tower type
    }
    public void hideTowerStats() {
        leftContainer.setVisible(false); // Hide upgrade button when no tower is selected
    }
    public Table getLeftContainer(){
        return leftContainer;
    }

    public void areYouDone(){
        if (!winDialogShown) {
            showWinDialog();
            winDialogShown = true;
        }
    }

    public void setSelectedTower(Entity selectedTower){
        this.currentlySelectedTower = selectedTower;
    }
    public void setRequestGoHome(boolean state){
        this.requestGoHome = state;
    }
    public Skin getSkin(){
        return skin;
    }
    public void updatePreviewHint(boolean show) {
        previewHintLabel.setVisible(show);
        previewHintImage.setVisible(show);
    }



}
