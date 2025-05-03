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
import game.TD.components.HitboxComponent;
import game.TD.components.PositionComponent;
import game.TD.components.TowerComponent;
import game.TD.UIManager;

public class TowerSelectionHandler extends InputAdapter {

    private final Camera camera;
    private final Engine engine;
    private final UIManager uiManager;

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

            if (clickedTower != null) {
                System.out.println("Tower selected"+ clickedTower);
                uiManager.showTowerStats(clickedTower);
            } else{
                Table leftContainer = uiManager.getLeftContainer();
                float lx = leftContainer.localToStageCoordinates(new Vector2(0, 0)).x;
                float ly = leftContainer.localToStageCoordinates(new Vector2(0, 0)).y;
                
                float width = leftContainer.getWidth();
                float height = leftContainer.getHeight();

                if (!(stageCoords.x >= lx && stageCoords.x <= lx + width &&
                    stageCoords.y >= ly && stageCoords.y <= ly + height)) {
                    uiManager.hideTowerStats();
                }
            }
        }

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
