package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import game.TD.components.LaserEffectComponent;
import game.TD.components.PlayerComponent;
import game.TD.components.TowerComponent;
import game.TD.entities.towers.TowerFactory;
import game.TD.entities.towers.TowerType;
import game.TD.TowerPreviewHandler;
import game.TD.targeting.TargetingMode;


public class TowerPlacementHandler extends InputAdapter {
    private final OrthographicCamera camera;
    private final BuildZoneManager buildZoneManager;
    private final UIManager uiManager;
    private final Engine engine; // Ashley Engine, for example
    private TowerType towerType;
    private TowerPreviewHandler towerPreviewHandler;
    private Entity playerEntity;


    public TowerPlacementHandler(
        OrthographicCamera camera,
        BuildZoneManager buildZoneManager,
        UIManager uiManager,
        TowerPreviewHandler towerPreviewHandler,
        Engine engine,
            Entity playerEntity
    ) {
        this.camera = camera;
        this.buildZoneManager = buildZoneManager;
        this.uiManager = uiManager;
        this.engine = engine;
        this.towerPreviewHandler = towerPreviewHandler;
        this.playerEntity = playerEntity;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {

        Vector3 touchPos = new Vector3(screenX, screenY, 0);
        camera.unproject(touchPos);
        float x = touchPos.x;
        float y = touchPos.y;

        towerType = uiManager.getSelectedTowerType();

        float radius = 34f;

        if (towerType != null
            && buildZoneManager.isBuildableCircle(x, y, radius)
            && !buildZoneManager.isCollidingWithTower(x, y, radius)) {

            Entity tower = TowerFactory.createTower(towerType, 1, TargetingMode.FIRST, x, y);
            PlayerComponent pc = playerEntity.getComponent(PlayerComponent.class);

            pc.gold -= tower.getComponent(TowerComponent.class).stats.price;
            uiManager.goldLabel.setText("Gold: "+pc.gold);
            uiManager.previewTowerBoxes(pc);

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

