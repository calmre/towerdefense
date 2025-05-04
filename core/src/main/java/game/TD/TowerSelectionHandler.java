package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import game.TD.components.*;
import game.TD.UIManager;

public class TowerSelectionHandler extends InputAdapter {

    private final Camera camera;
    private final Engine engine;
    private final UIManager uiManager;

    private Entity hoveredTower = null; // Track which tower is hovered
    private Entity selectedTower = null; // Track selected tower

    public TowerSelectionHandler(Camera camera, Engine engine, UIManager uiManager) {
        this.camera = camera;
        this.engine = engine;
        this.uiManager = uiManager;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == com.badlogic.gdx.Input.Buttons.LEFT) {

            Vector3 worldCoords3 = camera.unproject(new Vector3(screenX, screenY, 0));
            Vector2 worldCoords = new Vector2(worldCoords3.x, worldCoords3.y);
            Entity clickedTower = getTowerUnderCursor(worldCoords.x, worldCoords.y);
            Vector2 stageCoords = uiManager.getUiStage().screenToStageCoordinates(new Vector2(screenX, screenY));

            // Update selection state
            if (clickedTower != null) {
                // Clicked a tower -> keep or set highlight/selection
                if (selectedTower != clickedTower) {
                    if (selectedTower != null) {
                        selectedTower.remove(SelectedTowerComponent.class);
                    }
                    clickedTower.add(new SelectedTowerComponent());
                    selectedTower = clickedTower;
                }
                uiManager.showTowerStats(clickedTower);
                uiManager.showUpgradeButton(clickedTower);

            } else {
                // First check: did we click the UI?
                Table leftContainer = uiManager.getLeftContainer();
                float lx = leftContainer.localToStageCoordinates(new Vector2(0, 0)).x;
                float ly = leftContainer.localToStageCoordinates(new Vector2(0, 0)).y;
                float width = leftContainer.getWidth();
                float height = leftContainer.getHeight();

                boolean clickedUI = (stageCoords.x >= lx && stageCoords.x <= lx + width &&
                    stageCoords.y >= ly && stageCoords.y <= ly + height);

                if (!clickedUI) {
                    // Clicked OUTSIDE both tower and UI → clear selection & stats
                    if (selectedTower != null) {
                        selectedTower.remove(SelectedTowerComponent.class);
                        selectedTower = null;
                    }
                    uiManager.hideTowerStats();
                }
                // ELSE: clicked UI → do NOTHING, keep selection & stats as is
            }


        }

        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        Vector3 worldCoords3 = camera.unproject(new Vector3(screenX, screenY, 0));
        Vector2 worldCoords = new Vector2(worldCoords3.x, worldCoords3.y);
        Entity towerUnderMouse = getTowerUnderCursor(worldCoords.x, worldCoords.y);

        ImmutableArray<Entity> towers = engine.getEntitiesFor(
            Family.all(TowerComponent.class, PositionComponent.class, HighlightComponent.class).get()
        );

        for (Entity tower : towers) {
            HighlightComponent highlight = tower.getComponent(HighlightComponent.class);
            if (highlight != null) {
                highlight.isHovered = (tower == towerUnderMouse);
            }
        }

        hoveredTower = towerUnderMouse;
        return false;
    }

    private Entity getTowerUnderCursor(float x, float y) {
        ImmutableArray<Entity> towers = engine.getEntitiesFor(
            Family.all(TowerComponent.class, PositionComponent.class).get()
        );

        for (Entity tower : towers) {
            PositionComponent pos = tower.getComponent(PositionComponent.class);

            float dx = x - pos.center.x;
            float dy = y - pos.center.y;

            if (dx * dx + dy * dy <= 34f * 34f) {
                return tower;
            }
        }
        return null;
    }
}
