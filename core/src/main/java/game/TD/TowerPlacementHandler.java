package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import game.TD.entities.towers.TowerFactory;
import game.TD.entities.towers.TowerType;
import game.TD.TowerPreviewHandler;


public class TowerPlacementHandler extends InputAdapter {
    private final OrthographicCamera camera;
    private final BuildZoneManager buildZoneManager;
    private final UIManager uiManager;
    private final Engine engine; // Ashley Engine, for example
    private TowerType towerType;
    private TowerPreviewHandler towerPreviewHandler;


    public TowerPlacementHandler(
        OrthographicCamera camera,
        BuildZoneManager buildZoneManager,
        UIManager uiManager,
        TowerPreviewHandler towerPreviewHandler,
        Engine engine
    ) {
        this.camera = camera;
        this.buildZoneManager = buildZoneManager;
        this.uiManager = uiManager;
        this.engine = engine;
        this.towerPreviewHandler = towerPreviewHandler;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {

        Vector3 touchPos = new Vector3(screenX, screenY, 0);
        camera.unproject(touchPos);
        float x = touchPos.x;
        float y = touchPos.y;

        String selectedTower = uiManager.getSelectedTowerType();

        try {
            towerType = TowerType.valueOf(selectedTower.toUpperCase()); // assuming your enum matches naming
        } catch (IllegalArgumentException e) {
            return false;
        }
        float radius = 128f;

        if (towerType != null && buildZoneManager.isBuildableCircle(x, y, radius)) {
            towerPreviewHandler.setTowerType(towerType);
            Entity tower = TowerFactory.createTower(towerType, 1, x, y);
            engine.addEntity(tower);
            uiManager.clearSelectedTowerType();
            towerPreviewHandler.clearPreview(); // 👈 Hide the preview
            return true;
        }

        return false;
    }
    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        towerPreviewHandler.updatePosition(screenX, screenY);
        return false;
    }

}

