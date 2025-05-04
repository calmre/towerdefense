package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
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

import java.util.ArrayList;
import java.util.List;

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
    private ShaderProgram shader;
    private float timeAccumulator = 0f;


    public RenderSystem(OrthographicCamera camera, SpriteBatch batch,WaveManager waveManager, MapManager mapManager, OrthogonalTiledMapRenderer mapRenderer,
                        TowerPreviewHandler towerPreviewHandler,ShaderProgram shader){
        this.camera = camera;
        this.batch = batch;
        this.mapRenderer = mapRenderer;
        this.shapeRenderer = new ShapeRenderer();
        this.beamTexture = new Texture("towers/beam.png");
        this.towerPreviewHandler = towerPreviewHandler;
        this.mapManager = mapManager;
        this.waveManager = waveManager;
        this.shader = shader;

    }


    @Override
    public void addedToEngine(Engine engine) {
        renderEntities = engine.getEntitiesFor(Family.all(PositionComponent.class, SpriteComponent.class).get());
        towerEntities = engine.getEntitiesFor(Family.all(PositionComponent.class, TowerComponent.class, SpriteComponent.class,
            HighlightComponent.class).get());
        enemyEntities = engine.getEntitiesFor(Family.all(PositionComponent.class, EnemyComponent.class, SpriteComponent.class,
            HitboxComponent.class).get());
        explosions = engine.getEntitiesFor(Family.all(ExplosionEffectComponent.class).get());
        bullets = engine.getEntitiesFor(Family.all(PositionComponent.class, SpriteComponent.class, BulletComponent.class).get());
        lasers = engine.getEntitiesFor(Family.all(LaserEffectComponent.class).get());
        shapes = engine.getEntitiesFor(Family.all(ShapeComponent.class).get());
        highlights = engine.getEntitiesFor(Family.all(HighlightComponent.class).get());
        drones = engine.getEntitiesFor(Family.all(DroneComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        timeAccumulator += deltaTime;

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

// ----------- Draw enemies ----------1

        Color[] bonusColors = new Color[] {
            Color.CLEAR,      // bonus 0
            Color.WHITE,       // bonus 1
            Color.GREEN,      // bonus 2
            Color.BLUE,       // bonus 3
            Color.PURPLE,     // bonus 4
            Color.ORANGE,     // bonus 5
            Color.RED,        // bonus 6
            Color.GOLD,       // bonus 7 (define GOLD if not built-in)
            Color.CYAN,       // bonus 8
            Color.PINK        // bonus 9+
        };
        batch.setShader(shader);
        shader.setUniformi("u_highlight", 0); // enemies should be highlighted statically

        for (Entity enemy : enemyEntities) {
            PositionComponent position = enemy.getComponent(PositionComponent.class);
            SpriteComponent spriteComponent = enemy.getComponent(SpriteComponent.class);
            if (spriteComponent != null && spriteComponent.sprite != null && waveManager != null) {
                Sprite sprite = spriteComponent.sprite;
                sprite.setPosition(position.position.x, position.position.y);

                int wave = waveManager.getCurrentWave();
                int bonus = (wave >= 11) ? ((wave - 11) / 10 + 1) : 0;
                Color outlineColor = bonus < bonusColors.length ? bonusColors[bonus] : Color.PINK;
                if (outlineColor == Color.CLEAR) {
                    sprite.draw(batch); // just draw normally
                    continue;
                }
                shader.setUniformf("u_texelSize",
                    1f / sprite.getTexture().getWidth(),
                    1f / sprite.getTexture().getHeight());

                shader.setUniformf("u_hoverColor", outlineColor);
                shader.setUniformi("u_highlight", 1);
                shader.setUniformf("u_thickness", 1.5f); // Static outline
                sprite.draw(batch);
            }
        }
        batch.setShader(null);

// ----------- Draw bullets ----------
        for (Entity bullet : bullets) {
            PositionComponent position = bullet.getComponent(PositionComponent.class);
            SpriteComponent spriteComponent = bullet.getComponent(SpriteComponent.class);
            if (spriteComponent != null && spriteComponent.sprite != null) {
                Sprite sprite = spriteComponent.sprite;
                sprite.setPosition(position.position.x, position.position.y);
                sprite.draw(batch);
            }
        }
// ----------- Draw drones ----------

        for (Entity drone : drones) {
            PositionComponent position = drone.getComponent(PositionComponent.class);
            SpriteComponent spriteComponent = drone.getComponent(SpriteComponent.class);
            if (spriteComponent != null && spriteComponent.sprite != null) {
                Sprite sprite = spriteComponent.sprite;
                sprite.setPosition(position.position.x, position.position.y);
                sprite.draw(batch);
            }
        }

// ----------- Draw towers WITHOUT highlight ----------

        batch.setShader(shader);
// Set common uniforms for non-highlighted towers
        shader.setUniformi("u_highlight", 0);

// First pass: draw all non-highlighted towers
        for (Entity tower : towerEntities) {
            PositionComponent position = tower.getComponent(PositionComponent.class);
            SpriteComponent spriteComponent = tower.getComponent(SpriteComponent.class);
            HighlightComponent hc = tower.getComponent(HighlightComponent.class);

            if (spriteComponent != null && spriteComponent.sprite != null) {
                boolean shouldHighlight = (hc != null && (hc.isHovered || tower.getComponent(SelectedTowerComponent.class) != null));

                if (!shouldHighlight) {
                    Sprite sprite = spriteComponent.sprite;
                    sprite.setPosition(position.position.x, position.position.y);

                    shader.setUniformf("u_texelSize",
                        1f / sprite.getTexture().getWidth(),
                        1f / sprite.getTexture().getHeight());

                    sprite.draw(batch);
                }
            }
        }

// ----------- Draw towers WITH highlight ----------
// Second pass: draw all highlighted towers
        for (Entity tower : towerEntities) {
            PositionComponent position = tower.getComponent(PositionComponent.class);
            SpriteComponent spriteComponent = tower.getComponent(SpriteComponent.class);
            HighlightComponent hc = tower.getComponent(HighlightComponent.class);
            ShapeComponent sc = tower.getComponent(ShapeComponent.class);
            if (spriteComponent != null && spriteComponent.sprite != null && hc != null) {
                boolean isSelected = tower.getComponent(SelectedTowerComponent.class) != null;
                boolean shouldHighlight = (hc.isHovered || isSelected);
                if (shouldHighlight) {
                    batch.flush(); // or end/begin
                    Sprite sprite = spriteComponent.sprite;
                    sprite.setPosition(position.position.x, position.position.y);

                    shader.setUniformf("u_texelSize",
                        1f / sprite.getTexture().getWidth(),
                        1f / sprite.getTexture().getHeight());
                    shader.setUniformf("u_time", timeAccumulator);
                    shader.setUniformf("u_thicknessBase", 1.5f);   // minimum thickness
                    shader.setUniformf("u_pulseStrength", 0.8f);
                    shader.setUniformf("u_pulseStrength", 2f);   // how much it expands
                    shader.setUniformf("u_pulseSpeed", 4.0f);
                    shader.setUniformf("u_hoverColor", hc.highlightColor);
                    shader.setUniformi("u_highlight", 1);
                    shader.setUniformf("u_thickness", hc.thickness);

                    sprite.draw(batch);
                }
            }
        }

        batch.setShader(null);
        batch.end();


        // Handle explosions and lasers
        updateExplosionsAndLasers(deltaTime);
        renderLasers();
        renderEffects();

        // Now, handle rendering additional effects like zoomed rectangle, tower range, etc.
        batch.begin();
        renderCandidates();
        renderTowerRange();
        renderHitbox();
        renderTestBox(); // CHECK PLACEMENT FOR DRONES
        renderCircle();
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

    /*private void renderHighlights(){

        batch.setShader(shader);

        for(Entity tower : towerEntities){
            HighlightComponent hc = tower.getComponent(HighlightComponent.class);
            SpriteComponent sc = tower.getComponent(SpriteComponent.class);
            Sprite sprite = sc.sprite;

            if (hc != null) {
                Gdx.app.log("","highlighting");
                shader.setUniformf("u_hoverColor", hc.highlightColor);
                shader.setUniformi("u_highlight", 1);
                shader.setUniformf("u_thickness", hc.thickness);
            } else {
                Gdx.app.log("hc is","null");
                shader.setUniformi("u_highlight", 0);
            }
            sprite.draw(batch);
        }
        batch.setShader(null);
    }*/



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
