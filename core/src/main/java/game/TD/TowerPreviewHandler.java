package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import game.TD.components.*;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;

public class TowerPreviewHandler implements InputProcessor {

    private final OrthographicCamera camera;
    private final BuildZoneManager buildZoneManager;
    private final TextureAtlas atlas;
    private final Vector2 position = new Vector2();
    private final float radius = 34f;

    private TowerType currentTowerType;
    private Sprite previewSprite;
    private boolean visible = false;

    private Engine engine;
    public Entity circleEntity;
    private UIManager uiManager;

    public TowerPreviewHandler (OrthographicCamera camera, BuildZoneManager buildZoneManager, TextureAtlas atlas) {
        this.camera = camera;
        this.buildZoneManager = buildZoneManager;
        this.atlas = atlas;
    }
    public void setUIManager(UIManager uiManager){
        this.uiManager = uiManager;
    }

    public void init(Engine engine) {
        this.engine = engine;
    }

    public void setTowerType(TowerType towerType) {
        this.currentTowerType = towerType;
        if (currentTowerType != null) {
            uiManager.updatePreviewHint(true);
        } else {
            uiManager.updatePreviewHint(false);
        }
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

        uiManager.updatePreviewHint(false); // HIDE THE HINT WHEN CLEARED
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

    }

    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        if (visible && previewSprite != null) {
            previewSprite.draw(batch);


            batch.end();  // ShapeRenderer can't draw while SpriteBatch is drawing

            shapeRenderer.setProjectionMatrix(camera.combined);
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.setColor(0f, 0f, 1f, 0.1f);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.circle(position.x, position.y, TowerUpgradeTable.getStats(currentTowerType, 1).range);
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);

            batch.begin();
        }
    }


    public boolean hasPreview() {
        return visible && previewSprite != null;
    }

    // Getters
    public Vector2 getPosition() {
        return position;
    }


    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.ESCAPE) {
            uiManager.clearSelectedTowerType();
            clearPreview();
            return true; // Escape key handled
        }
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        return false;
    }

    @Override
    public boolean keyTyped(char character) {
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return false;
    }
    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

}
