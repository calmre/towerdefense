package game.TD;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import game.TD.components.*;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;
import game.TD.targeting.TargetingMode;
import game.TD.waves.WaveManager;

public class UIManager {

    private Stage uiStage;
    private BitmapFont font;
    private WaveManager waveManager;
    private Skin skin;
    private AssetManager assetManager;
    private TowerPreviewHandler towerPreviewHandler;
    private ImmutableArray<Entity> towers;
    private Label towerNameLabel;
    private Label levelLabel;
    private TextButton targetingButton;
    private Table leftPanel;
    private Entity selectedTower;
    private TextButton targetingModeButton;
    private TextButton upgradeButton;
    private TowerType towerType;
    public Table left;
    public Table leftContainer;
    private Label goldLabel;
    private Label healthLabel;
    private Entity playerEntity;
    private Table playerStats;


    public UIManager(WaveManager waveManager, BitmapFont font, TowerPreviewHandler towerPreviewHandler, Entity playerEntity) {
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

        leftContainer= new Table();
        leftContainer.pad(10);
        goldLabel = new Label(null,skin);
        healthLabel = new Label(null,skin);

        PlayerComponent pc = playerEntity.getComponent(PlayerComponent.class);

        goldLabel.setText("Gold: "+ pc.gold);
        healthLabel.setText("HP: "+ pc.health);


        upgradeButton = new TextButton("Upgrade",upgradeStyle);
        towerNameLabel = new Label(null, skin);
        levelLabel = new Label(null, skin);
        targetingModeButton = new TextButton(null, defaultStyle);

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

        leftContainer.setVisible(false);

        leftContainer.setBackground(skin.getDrawable("default-rect"));
        left.add(playerStats).width(400).height(80);
        left.row();
        left.add(leftContainer).left().width(200).height(350);


        left.debug();
        leftContainer.debug();
        playerStats.debug();



        uiStage.addActor(left);

        // LEFT CONTAINER END


        // Bottom Right Button Container
        Table bottomRight = new Table();
        bottomRight.setFillParent(true);
        bottomRight.bottom().right().pad(20);

        TextButton startWaveButton = new TextButton("Start Wave", defaultStyle);
        startWaveButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (waveManager.isWaveComplete()) {
                    waveManager.startNextWave();
                }
            }
        });

        bottomRight.add(startWaveButton).width(200).height(80);
        uiStage.addActor(bottomRight);


        // Right Panel
        Table rightPanel = new Table();
        rightPanel.top().right().padTop(50).padRight(20);
        rightPanel.setFillParent(true);

        Table boxContainer = new Table();
        boxContainer.left().top();

        String[] towerTypes = {"Basic", "Bomber", "AOE", "Sniper", "Laser", "Slow","Deployer","Buff"};
        for (String towerTypeString : towerTypes) {
            TextButton towerBox = new TextButton(towerTypeString, defaultStyle);
            towerBox.getLabel().setFontScale(1f);
            towerBox.pad(0);

            towerBox.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    // Convert the string to TowerType enum
                    TowerType towerType = TowerType.valueOf(towerTypeString.toUpperCase());

                    // Set the selected tower type to the preview handler
                    towerPreviewHandler.setTowerType(towerType);

                    // Also update the internal towerType field in UIManager
                    UIManager.this.towerType = towerType;  // Save the tower type in UIManager
                }
            });

            boxContainer.add(towerBox).left().width(100).height(100).pad(5).row();
        }

        ScrollPane scrollPane = new ScrollPane(boxContainer, skin);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollbarsOnTop(true);
        scrollPane.setForceScroll(false, true);
        scrollPane.layout();

        rightPanel.add(scrollPane).width(130).height(600).top().right();
        uiStage.addActor(rightPanel);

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

    public void showTowerStats(Entity tower) {
        leftContainer.setVisible(true);

        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        int currentLevel = towerComp.level;
        TowerType type = towerComp.type;
        TextButton.TextButtonStyle upgradeStyle = upgradeButton.getStyle();

        // Check if the tower can be upgraded (i.e., next level exists)
        boolean hasNextLevel = TowerUpgradeTable.getStats(type, currentLevel + 1) != null;
        upgradeStyle.fontColor = Color.WHITE;
        upgradeButton.setDisabled(false);
        upgradeButton.clearListeners();

        levelLabel.setText("Level: "+towerComp.level);
        towerNameLabel.setText("Tower: "+ towerComp.type.toString());

        // Upgrade button listener
        if (hasNextLevel) {
            upgradeButton.addListener(new ClickListener() {
                public void clicked(InputEvent event, float x, float y) {
                    upgradeTower(tower);
                    showTowerStats(tower);
                    levelLabel.setText("Level: "+towerComp.level);
                }
            });
        } else {
            upgradeButton.getStyle().fontColor = Color.GRAY;
            upgradeButton.setDisabled(true);
        }
        targetingModeButton.setText("Mode: " + towerComp.targetingMode.name());
        targetingModeButton.clearListeners();
        targetingModeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                towerComp.targetingMode = towerComp.targetingMode.next();
                targetingModeButton.setText("Mode: " + towerComp.targetingMode.name());
            }
        });


    }

    private void upgradeTower(Entity tower) {
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        int nextLevel = towerComp.level + 1;

        TowerStats newStats = TowerUpgradeTable.getStats(towerComp.type, nextLevel);
        if (newStats == null) return;
        towerComp.level = nextLevel;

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
   /* public void setPlayerEntity(Entity player){
        this.playerEntity = player;
    }
    public Entity getPlayerEntity(){
        return playerEntity;
    }*/
}
