package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import game.TD.actors.FloatingText;
import game.TD.components.*;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;
import game.TD.event.TowerSellEvent;
import game.TD.systems.PlayerSystem;
import game.TD.targeting.TargetingMode;
import game.TD.waves.WaveManager;

public class UIManager {
    private final Engine engine; // Add at the top

    private Stage uiStage;
    private BitmapFont font;
    private WaveManager waveManager;
    private Skin skin;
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
    private PlayerComponent pc;



    public UIManager(Engine engine,WaveManager waveManager, BitmapFont font, TowerPreviewHandler towerPreviewHandler, Entity playerEntity) {
        this.engine = engine;
        this.waveManager = waveManager;
        this.uiStage = new Stage(new ScreenViewport());
        this.font = font;
        this.towerPreviewHandler = towerPreviewHandler;
        this.playerEntity = playerEntity;

        loadSkin();
        createUI();
    }

    private void loadSkin() {
        skin = new Skin(Gdx.files.internal("uiskin.json"), new TextureAtlas(Gdx.files.internal("uiskin.atlas")));
    }

    private void createUI() {
        TextButton.TextButtonStyle defaultStyle = new TextButton.TextButtonStyle();
        defaultStyle.font = font;
        defaultStyle.up = skin.getDrawable("default-round");
        defaultStyle.down = skin.getDrawable("default-round");

        TextButton.TextButtonStyle upgradeStyle = new TextButton.TextButtonStyle();
        upgradeStyle.font = font;
        upgradeStyle.up = skin.getDrawable("default-round");
        upgradeStyle.down = skin.getDrawable("default-round");
        upgradeStyle.fontColor = Color.WHITE; // default color



        // LEFT CONTAINER START
        left = new Table();
        left.setFillParent(true); // Add this line
        left.top().left().pad(10);
        left.setTransform(false);

        playerStats = new Table();
        playerStats.pad(10);

        leftContainer = new Table();
        leftContainer.pad(10);
        goldLabel = new Label(null, skin);
        healthLabel = new Label(null, skin);

        pc = playerEntity.getComponent(PlayerComponent.class);

        goldLabel.setText("Gold: " + pc.playerGold);
        healthLabel.setText("HP: " + pc.playerHealth);


        upgradeButton = new TextButton("Upgrade", upgradeStyle);
        towerNameLabel = new Label(null, skin);
        levelLabel = new Label(null, skin);
        targetingModeButton = new TextButton(null, defaultStyle);
        sellButton = new TextButton("Sell Tower", defaultStyle);

        playerStats.add(goldLabel).width(180).height(60).padRight(2);
        playerStats.add(healthLabel).width(180).height(60).padRight(2);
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

        left.debug();
        leftContainer.debug();
        playerStats.debug();

        uiStage.addActor(left);


        // Bottom Right Button Container
        Table bottomRight = new Table();
        bottomRight.setFillParent(true);
        bottomRight.bottom().right().pad(20);


        // Right Panel START
        rightPanel = new Table();
        rightPanel.top().right().pad(10);
        rightPanel.setFillParent(true);

        waveTable = new Table();
        Label waveNo = new Label(null, skin);
        waveNo.setText("Wave : "+(waveManager.getCurrentWave()+1)+"/"+waveManager.getWaveSize());
        waveTable.add(waveNo).width(100).height(50).padRight(5);

        previewTowerBoxes(pc);




        uiStage.addActor(rightPanel);
        //Right Panel END

        TextButton startWaveButton = new TextButton("Start Wave", defaultStyle);
        startWaveButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (waveManager.isWaveComplete()) {
                    waveManager.startNextWave();
                    waveNo.setText("Wave : "+waveManager.getCurrentWave()+"/"+waveManager.getWaveSize());
                }
            }
        });

        bottomRight.add(startWaveButton).width(200).height(80);
        uiStage.addActor(bottomRight);
    }

    public void previewTowerBoxes(PlayerComponent pc){
        TextButton.TextButtonStyle towerBoxStyle = new TextButton.TextButtonStyle();
        towerBoxStyle.font = font;
        towerBoxStyle.up = skin.getDrawable("default-round");
        towerBoxStyle.down = skin.getDrawable("default-round");

        Table boxContainer = new Table();
        boxContainer.left().top();

        String[] towerTypes = {"Basic", "Bomber", "AOE", "Sniper", "Laser", "Slow", "Deployer", "Buff"};
        int[] price = {450, 550, 500, 500, 700, 450, 850, 1000};
        int i = 0;
        for (String towerTypeString : towerTypes) {
            String nameAndPrice = towerTypeString + "\n" + price[i];
            TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle(towerBoxStyle);
            boolean canAfford = pc.playerGold >= price[i];
            Gdx.app.log("canAfford", String.valueOf(canAfford));
            buttonStyle.fontColor = (canAfford) ? Color.WHITE : Color.GRAY;

            TextButton towerBox = new TextButton(nameAndPrice, buttonStyle);
            towerBox.setDisabled(true);
            towerBox.getLabel().setFontScale(1f);
            towerBox.pad(0);

            PlayerComponent currentPc = playerEntity.getComponent(PlayerComponent.class);
            boolean currentlyAffordable = currentPc.playerGold >= price[i];

            towerBox.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (currentlyAffordable) {
                        TowerType towerType = TowerType.valueOf(towerTypeString.toUpperCase());
                        towerPreviewHandler.setTowerType(towerType);
                        UIManager.this.towerType = towerType;
                    } else {
                        Vector2 buttonPos = towerBox.localToStageCoordinates(new Vector2(-towerBox.getWidth()/2, -towerBox.getHeight()/2));
                        showFloatingText("Cannot afford tower!",
                            new Vector2(
                                buttonPos.x + towerBox.getWidth()/2,
                                buttonPos.y + towerBox.getHeight()
                            ),Color.RED);
                    }
                }
            });


            boxContainer.add(towerBox).left().width(100).height(100).pad(5).row();
            i++;
        }
        if (towerScrollPane != null) {
            towerScrollPane.remove();
        }

        towerScrollPane = new ScrollPane(boxContainer, skin);
        towerScrollPane.setScrollingDisabled(true, false);
        towerScrollPane.setFadeScrollBars(false);
        towerScrollPane.setScrollbarsOnTop(true);
        towerScrollPane.setForceScroll(false, true);

        rightPanel.clearChildren(); // Clear existing children
        rightPanel.add(waveTable);
        rightPanel.row();
        rightPanel.add(towerScrollPane).width(130).height(600).top().right();
    }

    private void updateButtonState(TextButton button, boolean canAfford) {
        button.getStyle().fontColor = canAfford ? Color.WHITE : Color.GRAY;
        button.setDisabled(!canAfford);
        button.setTouchable(canAfford ? Touchable.enabled : Touchable.disabled);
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
    public void showUpgradeButton(Entity tower){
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
                    showUpgradeButton(tower);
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
            font,
            color,
            position
        );
        uiStage.addActor(text);
    }

    private void upgradeTower(Entity tower) {
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        int nextLevel = towerComp.level + 1;

        towerComp.level = nextLevel;
        towerComp.stats = TowerUpgradeTable.getStats(towerComp.type,nextLevel);

        towerComp.originalStats = towerComp.stats.copy();

        if(towerComp.type == TowerType.DEPLOYER){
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


}
