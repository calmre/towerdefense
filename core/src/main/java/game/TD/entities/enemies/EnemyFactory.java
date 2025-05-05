package game.TD.entities.enemies;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.waves.WaveManager;

import java.util.List;

public class EnemyFactory {
    private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/enemy.atlas"));

    public static Entity createEnemy(int wave, EnemyType enemyType, List<Vector2> path) {
        TextureRegion texture = ATLAS.findRegion(enemyType.spriteName);

        float baseHealth = enemyType.health;
        float scalingFactor = 0.12f; // gentler growth for smoother scaling
        float exponentialFactor = 1.035f;  // softer exponential curve

        float scaledHealth;

        if (wave <= 4) {
            scaledHealth = baseHealth;  // Preserve HP at 1 for early waves
        } else if (wave <= 40) {
            float linear_bonus = baseHealth + (wave * scalingFactor * baseHealth);
            scaledHealth = linear_bonus * (float)Math.pow(exponentialFactor, (wave - 4));
        } else {
            // Wave 41+ → flatten to linear growth from wave 40's health
            // Calculate wave 40 health first:
            float linear_bonus = baseHealth + (40 * scalingFactor * baseHealth);
            float wave40Health = linear_bonus * (float)Math.pow(exponentialFactor, (40 - 4));
            scaledHealth = wave40Health + (wave - 40) * 3f;  // +3 HP per wave after 40
        }

        int finalHealth;
        if (scaledHealth < 3) {
            finalHealth = Math.max(1, Math.round(scaledHealth));
        } else {
            finalHealth = Math.max(1, (int)Math.ceil(scaledHealth));
        }


        float speed = enemyType.speed;

        Entity enemy = new Entity();

        Sprite sprite = new Sprite(texture);
        sprite.setSize(100, 100);
        sprite.setOriginCenter();

        Vector2 spawnPoint = path.get(0).cpy();
        float offsetX = -sprite.getWidth() / 2f;
        float offsetY = -sprite.getHeight() / 2f;
        Vector2 adjustedSpawn = spawnPoint.cpy().add(offsetX, offsetY);

        SpriteComponent spriteComp = new SpriteComponent(sprite);
        sprite.setPosition(adjustedSpawn.x, adjustedSpawn.y);

        Vector2 direction = new Vector2(path.get(1)).sub(path.get(0)).nor();

        enemy.add(new PositionComponent(adjustedSpawn.x, adjustedSpawn.y, spriteComp));
        enemy.add(spriteComp);
        enemy.add(new DirectionComponent(direction));
        enemy.add(new VelocityComponent(speed));
        enemy.add(new WaypointComponent(path));
        enemy.add(new HealthComponent(finalHealth));
        enemy.add(new EnemyComponent(enemyType)); // we'll add this next
        enemy.add(new HitboxComponent(50f));
        //enemy.add(new SpawnWaveComponent(currentWaveIndex));

        return enemy;
    }

}
