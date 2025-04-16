package game.TD;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import game.TD.entities.towers.TowerType;

public class TowerPreviewHandler {

    private final OrthographicCamera camera;
    private final BuildZoneManager buildZoneManager;
    private final TextureAtlas atlas;
    private final Vector2 position = new Vector2();
    private final float radius = 128f;

    private TowerType currentTowerType;
    private Sprite previewSprite;
    private boolean visible = false;

    public TowerPreviewHandler(OrthographicCamera camera, BuildZoneManager buildZoneManager, TextureAtlas atlas) {
        this.camera = camera;
        this.buildZoneManager = buildZoneManager;
        this.atlas = atlas;
    }

    public void setTowerType(TowerType towerType) {
        this.currentTowerType = towerType;
        TextureRegion region = atlas.findRegion(towerType.getTextureName());
        System.out.println("check");

        if (region != null) {

            previewSprite = new Sprite(region);
            previewSprite.setSize(128, 128);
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

        boolean buildable = buildZoneManager.isBuildableCircle(position.x, position.y, radius);
        previewSprite.setColor(buildable ? 0f : 1f, buildable ? 1f : 0f, 0f, 0.5f); // green or red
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
