package game.TD.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import game.TD.components.PositionComponent;
import game.TD.components.SpriteComponent;


public class RenderSystem extends EntitySystem {
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Texture mapTexture;
    private ImmutableArray<Entity> renderEntities;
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
    }

    @Override
    public void update(float deltaTime) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(mapTexture, 0, 0, 1600, 900); // Draw updated map

        for (Entity entity : renderEntities) {
            PositionComponent position = entity.getComponent(PositionComponent.class);
            SpriteComponent spriteComponent = entity.getComponent(SpriteComponent.class);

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
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.BLUE);

        float centerX = camera.position.x;
        float centerY = camera.position.y;
           
        
        // Draw the rectangle
        shapeRenderer.circle(centerX, centerY, 100);

        shapeRenderer.end();
    }


}
