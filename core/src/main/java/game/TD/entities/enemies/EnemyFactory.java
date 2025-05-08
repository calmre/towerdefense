package game.TD.entities.enemies;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool;
import game.TD.components.*;
import game.TD.waves.WaveManager;

import java.util.ArrayList;
import java.util.List;

public class EnemyFactory {

    private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/enemy.atlas"));

    private final Pool<Entity> enemyPool;
    private Engine engine;
    public EnemyFactory(Engine engine) {
        this.engine = engine;
        enemyPool = new Pool<Entity>() {
            @Override
            protected Entity newObject() {
                return createNewEnemy();
            }
        };
    }

    // 1️⃣ Create the pooled enemy template
    private Entity createNewEnemy() {
        Entity enemy = new Entity();

        Sprite sprite = new Sprite(); // Will assign region later
        sprite.setSize(100, 100);
        sprite.setOriginCenter();

        SpriteComponent spriteComp = new SpriteComponent(sprite);
        enemy.add(spriteComp);
        enemy.add(new PositionComponent()); // no arguments
        enemy.add(new DirectionComponent()); // must initialize vector inside the no-arg constructor
        enemy.add(new VelocityComponent()); // no speed yet
        enemy.add(new WaypointComponent()); // empty list initialized inside
        enemy.add(new HealthComponent()); // health will be reset later
        enemy.add(new EnemyComponent()); // enemy type set later
        enemy.add(new HitboxComponent()); // radius set later

        return enemy;
    }

    // 2️⃣ Public method to get an enemy from the pool
    public Entity obtainEnemy(int wave, EnemyType enemyType, List<Vector2> path) {
        Entity enemy = enemyPool.obtain();
        resetEnemy(enemy, wave, enemyType, path);

        if (engine.getEntities().contains(enemy, true)) {
            Gdx.app.error("EnemyFactory", "OBTAINED ENEMY STILL IN ENGINE: " + enemy);
        } else {
            Gdx.app.log("EnemyFactory", "Obtained clean enemy: " + enemy);
        }
        return enemy;
    }

    // 3️⃣ Public method to free an enemy back to the pool
    public void freeEnemy(Entity enemy) {
        if (engine.getEntities().contains(enemy, true)) {
            Gdx.app.error("EnemyFactory", "WARNING: freeing enemy that is still registered in the engine! " + enemy);
        } else {
            Gdx.app.log("EnemyFactory", "Freeing a CLEAN enemy: " + enemy);
        }
        enemyPool.free(enemy);
    }


    // 4️⃣ Reset the enemy fields for each spawn
    private void resetEnemy(Entity enemy, int wave, EnemyType enemyType, List<Vector2> path) {
        // --- remove old Components ---
        if (!engine.getEntities().contains(enemy, true)) {
            // Only clean up Slowness and Poison if it's NOT already in the Engine
            // (meaning freshly recycled from pool, not during battle)
            enemy.remove(SlownessComponent.class);
            enemy.remove(PoisonComponent.class);
        }
        // --- Sprite ---
        TextureRegion texture = ATLAS.findRegion(enemyType.spriteName);
        SpriteComponent spriteComp = enemy.getComponent(SpriteComponent.class);
        spriteComp.sprite.setRegion(texture);
        switch(enemyType){
            case FAST:
                spriteComp.sprite.setSize(180,90);
                break;
            case BOSS:
                spriteComp.sprite.setSize(200,200);
                break;
            case AIR_BOSS:
                spriteComp.sprite.setSize(200,200);
                break;
            default:
                spriteComp.sprite.setSize(100,100);
                break;
        }
        spriteComp.sprite.setOriginCenter();

        // --- Position ---
        Vector2 spawnPoint = path.get(0).cpy();
        float offsetX = -spriteComp.sprite.getWidth() / 2f;
        float offsetY = -spriteComp.sprite.getHeight() / 2f;
        Vector2 adjustedSpawn = spawnPoint.cpy().add(offsetX, offsetY);

        PositionComponent posComp = enemy.getComponent(PositionComponent.class);
        posComp.position.set(adjustedSpawn);
        spriteComp.sprite.setPosition(adjustedSpawn.x, adjustedSpawn.y);

        // --- Direction ---
        Vector2 direction = new Vector2(path.get(1)).sub(path.get(0)).nor();
        enemy.getComponent(DirectionComponent.class).direction.set(direction);

        // --- Speed ---

        VelocityComponent velocity = enemy.getComponent(VelocityComponent.class);
        velocity.speed = enemyType.speed;
        velocity.originalSpeed = enemyType.speed;

        // --- Waypoints ---
        WaypointComponent waypointComp = enemy.getComponent(WaypointComponent.class);
        waypointComp.waypoints.clear();
        waypointComp.waypoints.addAll(path);
        waypointComp.currentIndex = 0;

        // --- Health ---
        HealthComponent healthComp = enemy.getComponent(HealthComponent.class);
        healthComp.health = calculateHealth(wave, enemyType.health);
        healthComp.isDead = false;

        // --- Enemy Type ---
        EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);
        enemyComp.type = enemyType;

        // --- Hitbox ---
        enemy.getComponent(HitboxComponent.class).radius = 50f;
    }

    // 5️⃣ Health scaling function
    private int calculateHealth(int wave, float baseHealth) {
        float scalingFactor = 0.12f;
        float exponentialFactor = 1.035f;
        float scaledHealth;

        if (wave <= 4) {
            scaledHealth = baseHealth;
        } else if (wave <= 40) {
            float linear_bonus = baseHealth + (wave * scalingFactor * baseHealth);
            scaledHealth = linear_bonus * (float)Math.pow(exponentialFactor, (wave - 4));
        } else {
            float linear_bonus = baseHealth + (40 * scalingFactor * baseHealth);
            float wave40Health = linear_bonus * (float)Math.pow(exponentialFactor, (40 - 4));
            scaledHealth = wave40Health + (wave - 40) * 3f;
        }

        return scaledHealth < 3 ? Math.max(1, Math.round(scaledHealth)) :
            Math.max(1, (int)Math.ceil(scaledHealth));
    }
}
