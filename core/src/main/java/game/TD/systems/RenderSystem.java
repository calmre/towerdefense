package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import game.TD.MapManager;
import game.TD.TowerPreviewHandler;
import game.TD.components.*;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerUpgradeTable;
import game.TD.waves.WaveManager;

public class RenderSystem extends EntitySystem {
    private final SpriteBatch batch;
    private final OrthographicCamera camera;
    private Texture beamTexture;
    private ShapeRenderer shapeRenderer;
    private OrthogonalTiledMapRenderer mapRenderer;
    private ImmutableArray<Entity> renderEntities, towerEntities, explosions, enemyEntities, lasers, bullets,shapes,highlights,drones;
    private TowerPreviewHandler towerPreviewHandler;
    private TiledMapTileLayer currentVisibleLayer;
    private MapManager mapManager;
    private WaveManager waveManager;

    public RenderSystem(OrthographicCamera camera, SpriteBatch batch,WaveManager waveManager, MapManager mapManager, OrthogonalTiledMapRenderer mapRenderer,
                        TowerPreviewHandler towerPreviewHandler){
        this.camera = camera;
        this.batch = batch;
        this.mapRenderer = mapRenderer;
        this.shapeRenderer = new ShapeRenderer();
        this.beamTexture = new Texture("towers/beam.png");
        this.towerPreviewHandler = towerPreviewHandler;
        this.mapManager = mapManager;
        this.waveManager = waveManager;

    }


    @Override
    public void addedToEngine(Engine engine) {
        renderEntities = engine.getEntitiesFor(Family.all(PositionComponent.class, SpriteComponent.class).get());
        towerEntities = engine.getEntitiesFor(Family.all(PositionComponent.class, TowerComponent.class, SpriteComponent.class).get());
        enemyEntities = engine.getEntitiesFor(Family.all(PositionComponent.class, EnemyComponent.class, SpriteComponent.class, HitboxComponent.class).get());
        explosions = engine.getEntitiesFor(Family.all(ExplosionEffectComponent.class).get());
        bullets = engine.getEntitiesFor(Family.all(PositionComponent.class, SpriteComponent.class, BulletComponent.class).get());
        lasers = engine.getEntitiesFor(Family.all(LaserEffectComponent.class).get());
        shapes = engine.getEntitiesFor(Family.all(ShapeComponent.class).get());
        highlights = engine.getEntitiesFor(Family.all(HighlightComponent.class).get());
        drones = engine.getEntitiesFor(Family.all(DroneComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        updateMapLayers();
        renderMap();

        batch.begin();


        if (towerPreviewHandler.hasPreview()) {
            towerPreviewHandler.render(batch);
        }
        batch.end();


        // Now start another batch for rendering entities (sprites)
        batch.begin();
        for (Entity entity : renderEntities) {
            PositionComponent position = entity.getComponent(PositionComponent.class);
            SpriteComponent spriteComponent = entity.getComponent(SpriteComponent.class);
            if (spriteComponent != null && spriteComponent.sprite != null) {
                Sprite sprite = spriteComponent.sprite;
                sprite.setPosition(position.position.x, position.position.y);
                sprite.draw(batch);
            }
        }
        batch.end(); // End the batch for entities rendering

        // Handle explosions and lasers
        updateExplosionsAndLasers(deltaTime);
        renderLasers();
        renderEffects();

        // Now, handle rendering additional effects like zoomed rectangle, tower range, etc.
        batch.begin();
        renderCandidates();
        renderZoomedRectangle();
        renderTowerRange();
        renderHitbox();
      //  renderBulletHitbox();
        renderTestBox(); // CHECK PLACEMENT FOR DRONES
        renderCircle();
        renderHighlight();
        batch.end();
    }


    private void updateExplosionsAndLasers(float deltaTime) {
        for (int i = explosions.size() - 1; i >= 0; i--) {
            Entity explosion = explosions.get(i);
            ExplosionEffectComponent effect = explosion.getComponent(ExplosionEffectComponent.class);
            effect.elapsedTime += deltaTime;
            if (effect.elapsedTime >= effect.duration) {
                getEngine().removeEntity(explosion);
            }
        }

        for (int i = lasers.size() - 1; i >= 0; i--) {
            Entity laser = lasers.get(i);
            LaserEffectComponent effect = laser.getComponent(LaserEffectComponent.class);
            effect.elapsedTime += deltaTime;
            if (effect.elapsedTime >= effect.duration) {
                getEngine().removeEntity(laser);
            }
        }
    }

    private void renderLasers() {
        batch.begin();
        for (Entity laser : lasers) {
            LaserEffectComponent effect = laser.getComponent(LaserEffectComponent.class);
            Sprite beamSprite = new Sprite(beamTexture);

            Vector2 start = effect.position.cpy();
            Vector2 direction = effect.direction.cpy().nor();
            float length = effect.range;
            float thickness = 10f;
            Vector2 end = start.cpy().add(direction.scl(length));

            float angleDeg = MathUtils.radiansToDegrees * MathUtils.atan2(end.y - start.y, end.x - start.x);

            beamSprite.setSize(length, thickness);
            beamSprite.setOrigin(0, thickness / 2f);
            beamSprite.setRotation(angleDeg);
            beamSprite.setPosition(start.x, start.y - thickness / 2f);
            beamSprite.draw(batch);
        }
        batch.end();
    }

    private void renderEffects() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 0, 0, 0.1f);

        for (Entity explosion : explosions) {
            ExplosionEffectComponent effect = explosion.getComponent(ExplosionEffectComponent.class);
            shapeRenderer.circle(effect.position.x, effect.position.y, effect.radius);
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void renderZoomedRectangle() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.RED);

        float zoomFactor = 0.7f;
        float width = 1600 * zoomFactor;
        float height = 900 * zoomFactor;

        float centerX = camera.position.x - width / 2;
        float centerY = camera.position.y - height / 2;

        shapeRenderer.rect(centerX, centerY, width, height);
        shapeRenderer.end();
    }




    private void renderCircle(){
        shapeRenderer.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 1, 0.1f);

        for (Entity circle : shapes) {
            ShapeComponent cir = circle.getComponent(ShapeComponent.class);
            shapeRenderer.circle(cir.center.x, cir.center.y, cir.radius);
            shapeRenderer.circle(cir.center.x, cir.center.y, cir.range);
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void renderHighlight(){
        shapeRenderer.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 1, 0, 0.1f);
        for (Entity highlight : highlights) {
            HighlightComponent highlightComp = highlight.getComponent(HighlightComponent.class);
            Vector2 center = highlightComp.position.cpy().add(highlightComp.sprite.getWidth()/2,highlightComp.sprite.getHeight()/2);
            shapeRenderer.circle(center.x, center.y, 108);

            /* highlightSprite = new Sprite(highlightComp.sprite);
            highlightSprite.setColor(Color.YELLOW); // Highlight color
            highlightSprite.setScale(2f); // Slightly larger
            highlightSprite.setPosition(highlightComp.position.x, highlightComp.position.y);
            System.out.println("gusion");*/
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }



    private void renderTowerRange() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 1, 0.1f);

        for (Entity tower : towerEntities) {
            PositionComponent pos = tower.getComponent(PositionComponent.class);
            TowerComponent towerComponent = tower.getComponent(TowerComponent.class);
            SpriteComponent spriteComponent = tower.getComponent(SpriteComponent.class);
            TowerStats stats = towerComponent.stats;
            float w = spriteComponent.sprite.getWidth();
            float h = spriteComponent.sprite.getHeight();
            float cx = pos.position.x + w / 2;
            float cy = pos.position.y + h / 2;

            shapeRenderer.circle(cx, cy, stats.range);
            shapeRenderer.rect(pos.position.x, pos.position.y, w, h);

        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void renderHitbox() {

        shapeRenderer.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 0, 0, 0.1f);

        for (Entity enemy : enemyEntities) {
            PositionComponent pos = enemy.getComponent(PositionComponent.class);
            SpriteComponent sprite = enemy.getComponent(SpriteComponent.class);
            HitboxComponent hitbox = enemy.getComponent(HitboxComponent.class);

            float centerX = pos.position.x + sprite.sprite.getWidth() / 2;
            float centerY = pos.position.y + sprite.sprite.getHeight() / 2;
            shapeRenderer.circle(centerX, centerY, hitbox.radius);
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

    }


    private void renderTestBox() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.RED);

        for (Entity drone : drones) {
            PositionComponent pos = drone.getComponent(PositionComponent.class);
            shapeRenderer.rect(pos.position.x,pos.position.y, 5,5);
        }
        shapeRenderer.end();

    }
        private void renderCandidates() {
            shapeRenderer.setProjectionMatrix(camera.combined);

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.RED);
            for (Entity candidate : shapes) {
                ShapeComponent pos = candidate.getComponent(ShapeComponent.class);
                shapeRenderer.rect(pos.center.x, pos.center.y,2,2);
            }
            shapeRenderer.end();
        }


        private void renderBulletHitbox() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 1, 0, 1f);

        for (Entity bullet : bullets) {
            PositionComponent pos = bullet.getComponent(PositionComponent.class);
            SpriteComponent sprite = bullet.getComponent(SpriteComponent.class);
            BulletComponent bulletComp = bullet.getComponent(BulletComponent.class);

            float centerX = pos.position.x + sprite.sprite.getWidth() / 2;
            float centerY = pos.position.y + sprite.sprite.getHeight() / 2;

            shapeRenderer.circle(centerX, centerY, bulletComp.radius);
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void updateMapLayers() {
        // Hide all layers first
        for (TiledMapTileLayer layer : mapManager.allLayers) {
            layer.setVisible(false);
        }
        if(waveManager.isWaveComplete()){
            switch(waveManager.getCurrentWave()){
                case 1:
                    mapManager.setVisibleLayer("Tile Layer 2");
                    //ANIM
                    break;
                case 2:
                    mapManager.setVisibleLayer("Tile Layer 3");

                    break;
                case 3:
                    mapManager.setVisibleLayer("Tile Layer 4");

                    break;
            }
        }

        // Make sure only this layer is visible
        mapManager.currentVisibleLayer.setVisible(true);
    }

    private void renderMap() {
        mapRenderer.setView(camera);
        mapRenderer.render(); // This will only render visible layers
    }



    @Override
    public void removedFromEngine(Engine engine) {
        dispose();
    }
    public void dispose() {
        if (beamTexture != null) beamTexture.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        mapRenderer.dispose();
    }
}
