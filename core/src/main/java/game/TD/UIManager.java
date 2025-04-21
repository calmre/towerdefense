package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import game.TD.components.TowerComponent;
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


    public UIManager(WaveManager waveManager, BitmapFont font, TowerPreviewHandler towerPreviewHandler) {
        this.waveManager = waveManager;
        this.uiStage = new Stage(new ScreenViewport());
        this.font = font;
        this.towerPreviewHandler = towerPreviewHandler;

        loadSkin();
        createUI();
    }

    private void loadSkin() {
        skin = new Skin(Gdx.files.internal("uiskin.json"), new TextureAtlas(Gdx.files.internal("uiskin.atlas")));
    }

    private void createUI() {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.up = skin.getDrawable("default-round");
        style.down = skin.getDrawable("default-round");

        leftPanel = new Table();
        leftPanel.top().left().pad(10);
        leftPanel.setFillParent(true);
        leftPanel.setVisible(false); // Hide initially

        // Bottom Right Button Container
        Table bottomRight = new Table();
        bottomRight.setFillParent(true);
        bottomRight.bottom().right().pad(20);

        TextButton startWaveButton = new TextButton("Start Wave", style);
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

        towerNameLabel = new Label("Tower: ", skin);
        levelLabel = new Label("Level: ", skin);
        targetingButton = new TextButton("Targeting: FIRST", skin);
        targetingModeButton = new TextButton("Mode: ", skin);
        upgradeButton = new TextButton("Upgrade", skin);
        upgradeButton.setVisible(false); // Hidden until necessary


        // Right Panel
        Table rightPanel = new Table();
        rightPanel.top().right().padTop(50).padRight(20);
        rightPanel.setFillParent(true);

        Table boxContainer = new Table();
        boxContainer.left().top();

        String[] towerTypes = {"Basic", "Bomber", "AOE", "Sniper", "Laser", "Slow"};
        for (String towerTypeString : towerTypes) {
            TextButton towerBox = new TextButton(towerTypeString, style);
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

        // Left Panel
        targetingModeButton = new TextButton("Mode: ", skin);
        targetingModeButton.setVisible(false);
        targetingModeButton.setPosition(20, 120);
        uiStage.addActor(targetingModeButton);

        leftPanel = new Table();
        leftPanel.left().top().pad(10);
        leftPanel.setFillParent(true);
        leftPanel.setVisible(false);

        towerNameLabel = new Label("Tower: ", skin);
        levelLabel = new Label("Level: ", skin);
        targetingButton = new TextButton("Targeting: FIRST", skin);

        targetingButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedTower != null) {
                    TowerComponent towerComp = selectedTower.getComponent(TowerComponent.class);
                    towerComp.targetingMode = getNextTargetingStrategy(towerComp.targetingMode);
                    targetingButton.setText("Targeting: " + towerComp.targetingMode.name());
                }
            }
        });

        leftPanel.add(towerNameLabel).left().row();
        leftPanel.add(levelLabel).left().row();
        leftPanel.add(upgradeButton).width(180).row();
        leftPanel.add(targetingButton).width(180).row();

        // Add the left panel to the stage
        uiStage.addActor(leftPanel);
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

    public void showUpgradeButton(Entity tower) {
        // Get the TowerComponent and current level
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        int currentLevel = towerComp.level;
        TowerType type = towerComp.type;

        // Check if the tower can be upgraded (i.e., next level exists)
        boolean hasNextLevel = TowerUpgradeTable.getStats(type, currentLevel + 1) != null;
        upgradeButton.setDisabled(!hasNextLevel);
        upgradeButton.setVisible(true);
        upgradeButton.clearListeners();

        // Upgrade button listener
        if (hasNextLevel) {
            upgradeButton.addListener(new ClickListener() {
                public void clicked(InputEvent event, float x, float y) {
                    upgradeTower(tower);
                }
            });
        } else {
            // If no upgrade is available, show the button as disabled
            upgradeButton.getStyle().fontColor = Color.GRAY;
        }

        // Targeting Mode Button visibility and update
        targetingModeButton.setVisible(true);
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
    public void hideUpgradeButton() {
        upgradeButton.setVisible(false); // Hide upgrade button when no tower is selected
        targetingModeButton.setVisible(false); // Hide targeting mode button as well
        towerNameLabel.setText("Tower: ");
        levelLabel.setText("Level: ");
    }

}
