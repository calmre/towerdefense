package game.TD.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;


public class RenderSystem extends EntitySystem {
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Texture mapTexture;
    private ImmutableArray<Entity> renderEntities,towerEntities;
    private ShapeRenderer shapeRenderer;// Store map texture


    public RenderSystem(OrthographicCamera camera, SpriteBatch batch, Texture initialMap) {
        this.camera = camera;
        this.batch = batch;
        this.mapTexture = initialMap;
        this.shapeRenderer = new ShapeRenderer();
    }

    public void updateMap(Texture newMap) {
        if (this.mapTexture != null) {
            this.mapTexture.dispose();  // Dispose old texture
        }
        this.mapTexture = newMap;
    }

    @Override
    public void addedToEngine(Engine engine) {
        renderEntities = engine.getEntitiesFor(Family.all(PositionComponent.class, SpriteComponent.class).get());
        towerEntities = engine.getEntitiesFor(Family.all(PositionComponent.class, TowerComponent.class,SpriteComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(mapTexture, 0, 0, 1600, 900); // Draw updated map



        for (Entity entities : renderEntities) {
            PositionComponent position = entities.getComponent(PositionComponent.class);
            SpriteComponent spriteComponent = entities.getComponent(SpriteComponent.class);

            if (spriteComponent != null && spriteComponent.sprite != null) {
                Sprite sprite = spriteComponent.sprite;
                sprite.setPosition(position.position.x, position.position.y);
                sprite.draw(batch);
            }
        }



        batch.end();

        renderZoomedRectangle();
        renderTowerRange();

    }


    @Override
    public void removedFromEngine(Engine engine) {
        if (mapTexture != null) {
            mapTexture.dispose();
        }
    }

    private void renderZoomedRectangle() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.RED);

        // Calculate zoomed screen dimensions (0.3x zoom)
        float zoomFactor = 0.7f;
        float width = 1600 * zoomFactor;
        float height = 900 * zoomFactor;

        // Center the rectangle at the camera's position
        float centerX = camera.position.x - width / 2;
        float centerY = camera.position.y - height / 2;

        // Draw the rectangle
        shapeRenderer.rect(centerX, centerY, width, height);

        shapeRenderer.end();
    }

    private void renderTowerRange(){
        shapeRenderer.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 1, 0.1f); // Red color with 50% transparency


        for (Entity tower : towerEntities) { // Assuming 'towerEntities' holds all tower entities
            PositionComponent position = tower.getComponent(PositionComponent.class);
            TowerComponent towerComponent = tower.getComponent(TowerComponent.class);
            SpriteComponent spriteComponent = tower.getComponent(SpriteComponent.class);

            float towerWidth = spriteComponent.sprite.getWidth();
            float towerHeight = spriteComponent.sprite.getHeight();


            if (position != null && towerComponent != null) {
                float centerX = position.position.x+towerWidth/2;
                float centerY = position.position.y+towerHeight/2;
                float range = towerComponent.getRange(); // Tower's attack range

                shapeRenderer.circle(centerX, centerY, range);
            }
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND); // Disable blending after drawing

    }


}
