package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import game.TD.components.*;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;
import game.TD.systems.RenderSystem;

public class TowerPreviewHandler {

    private final OrthographicCamera camera;
    private final BuildZoneManager buildZoneManager;
    private final TextureAtlas atlas;
    private final Vector2 position = new Vector2();
    private final float radius = 34f;

    private TowerType currentTowerType;
    private Sprite previewSprite;
    private boolean visible = false;

    private Engine engine;
    private Entity circleEntity;

    public TowerPreviewHandler(OrthographicCamera camera, BuildZoneManager buildZoneManager, TextureAtlas atlas) {
        this.camera = camera;
        this.buildZoneManager = buildZoneManager;
        this.atlas = atlas;
    }

    public void init(Engine engine) {
        this.engine = engine;

        circleEntity = new Entity();
        circleEntity.add(new CircleComponent(position.cpy(), radius));
        engine.addEntity(circleEntity);
    }

    public void setTowerType(TowerType towerType) {
        this.currentTowerType = towerType;
        TextureRegion region = atlas.findRegion(towerType.getTextureName());

        if (region != null) {
            previewSprite = new Sprite(region);
            previewSprite.setSize(216, 216);
            previewSprite.setOriginCenter();
            visible = true;
        } else {

            clearPreview(); // fallback in case texture is missing
        }
    }

    public void clearPreview() {
        currentTowerType = null;
        previewSprite = null;
        visible = false;
    }

    public void updatePosition(float screenX, float screenY) {
        if (!visible || previewSprite == null) return;

        Vector3 worldPos = camera.unproject(new Vector3(screenX, screenY, 0));
        position.set(worldPos.x, worldPos.y);
        previewSprite.setCenter(position.x, position.y);

        TowerStats stats = TowerUpgradeTable.getStats(currentTowerType, 1);

        boolean buildable = buildZoneManager.isBuildableCircle(position.x, position.y, radius) &&
            !buildZoneManager.isCollidingWithTower(position.x, position.y, radius);
        previewSprite.setColor(buildable ? 0f : 1f, buildable ? 1f : 0f, 0f, 0.5f); // green or red

        if (circleEntity != null) {

            CircleComponent circle = circleEntity.getComponent(CircleComponent.class);
            if (circle != null) {
                circle.center.set(position);
                circle.radius = radius;
                circle.range = stats.range;
            }

        }
    }

    public void render(SpriteBatch batch) {
        if (visible && previewSprite != null) {
            previewSprite.draw(batch);
        }
    }

    public boolean hasPreview() {
        return visible && previewSprite != null;
    }

    // Getters
    public Vector2 getPosition() {
        return position;
    }

    public boolean isVisible() {
        return visible;
    }

    public TowerType getCurrentTowerType() {
        return currentTowerType;
    }
}
