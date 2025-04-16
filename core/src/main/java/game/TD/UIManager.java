package game.TD;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import game.TD.entities.towers.TowerType;
import game.TD.waves.WaveManager;


public class UIManager{

    private Stage uiStage;
    private BitmapFont font;
    private WaveManager waveManager;
    private Skin skin; // Add skin for UI
    private AssetManager assetManager; // Manage assets
    private TowerPreviewHandler towerPreviewHandler;

    public UIManager(WaveManager waveManager, BitmapFont font,TowerPreviewHandler towerPreviewHandler) {
        this.waveManager = waveManager;
        this.uiStage = new Stage(new ScreenViewport()); // screen-size viewport for UI only
        this.font = font; // or load a custom font if you want
        this.towerPreviewHandler = towerPreviewHandler;

        loadSkin();
        createUI();

    }

    // Load the skin from an atlas and json
    private void loadSkin() {
        skin = new Skin(Gdx.files.internal("uiskin.json"), new TextureAtlas(Gdx.files.internal("uiskin.atlas")));
    }

    // Set up all UI elements
    private void createUI() {
        // Create TextButton Style
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.up = skin.getDrawable("default-round"); // Use skin drawable for button's up state
        style.down = skin.getDrawable("default-round");


        // === Bottom Right Button Container === //
        Table bottomRight = new Table();
        bottomRight.setFillParent(true);
        bottomRight.bottom().right().pad(20); // aligns to bottom right with padding

        TextButton startWaveButton = new TextButton("Start Wave", style);
        startWaveButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (waveManager.isWaveComplete()) {
                    waveManager.startNextWave();
                }
            }
        });

        bottomRight.add(startWaveButton).width(200).height(80); // adjust size as you like

        // Add the bottom right table to the stage
        uiStage.addActor(bottomRight);


        // ========================================================= Right Side Rectangle Container === // START
        Table rightPanel = new Table();
        rightPanel.top().right().padTop(50).padRight(20);
        rightPanel.setFillParent(true);

        // Inner table to hold the "box buttons"
        Table boxContainer = new Table();
        boxContainer.left().top();

        String[] towerTypes = {"Basic", "Bomber", "AOE", "Sniper", "Laser", "Slow"};

        for (String towerTypeString : towerTypes) {
            TextButton towerBox = new TextButton(towerTypeString, style);
            towerBox.getLabel().setFontScale(1f); // Optional: Ensure consistent text scale
            towerBox.pad(0); // Prevent extra padding affecting box size

            towerBox.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    towerType = TowerType.valueOf(towerTypeString.toUpperCase());
                    towerPreviewHandler.setTowerType(towerType);
                }
            });

            // Set fixed layout size too (forces the table cell to respect fixed size)
            boxContainer.add(towerBox)
                .left() // Align the button to the left
                .width(100).height(100) // Adjust based on your scrollPane width
                .pad(5)
                .row();
        }

        // ScrollPane to scroll through the 6 boxes
        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        ScrollPane scrollPane = new ScrollPane(boxContainer, skin);
        scrollPane.setScrollingDisabled(true, false); // only vertical scrolling
        scrollPane.setFadeScrollBars(false); // always visible
        scrollPane.setScrollbarsOnTop(true);
        scrollPane.setForceScroll(false, true); // only scroll if needed
        scrollPane.layout(); // Force layout update

        // Add ScrollPane to the right panel
        rightPanel.add(scrollPane).width(130).height(600).top().right();

        // Add to UI
        uiStage.addActor(rightPanel);

        // ==================================================== Right Side Rectangle Container === // END





    }

    // Update the UI stage
    public void update(float deltaTime) {
        uiStage.act(deltaTime);
        uiStage.draw();
    }

    // Getter for the UI Stage, in case you need to add more elements
    public Stage getUiStage() {
        return uiStage;
    }

    public void dispose() {
        if (uiStage != null) {
            uiStage.dispose();
        }
        if (skin != null) {
            skin.dispose(); // Dispose skin assets
        }
    }

    private TowerType towerType;

    public TowerType getSelectedTowerType() {
        return towerType;
    }

    public void clearSelectedTowerType() {
        towerType = null;
    }

}
