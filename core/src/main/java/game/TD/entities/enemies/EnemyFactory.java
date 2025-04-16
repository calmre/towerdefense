package game.TD.entities.enemies;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;

import java.util.List;

public class EnemyFactory {
    private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/enemy.atlas"));

    public static Entity createEnemy(String enemyType, List<Vector2> path) {
        TextureRegion texture;
        float health, speed;

        switch (enemyType) {
            case "BASIC":
                texture = ATLAS.findRegion("worm");
                health = 1;
                speed = 200;
                break;
            case "GRUNT":
                texture = ATLAS.findRegion("crab");
                health = 50;
                speed = 80;
                break;
            case "FAST":
                texture = ATLAS.findRegion("beetle");
                health = 1;
                speed = 500;
                break;
            default:
                throw new IllegalArgumentException("Unknown Enemy Type: " + enemyType);
        }

        Entity enemy = new Entity();

        // Set up sprite and center origin
        Sprite sprite = new Sprite(texture);
        sprite.setSize(texture.getRegionWidth(), texture.getRegionHeight());
        sprite.setOriginCenter();

        // Offset position so that sprite center aligns with spawn point
        Vector2 spawnPoint = path.get(0).cpy();
        float offsetX = -sprite.getWidth() / 2f;
        float offsetY = -sprite.getHeight() / 2f;
        Vector2 adjustedSpawn = spawnPoint.cpy().add(offsetX, offsetY);

        // Sprite component using adjusted position
        SpriteComponent spriteComp = new SpriteComponent(sprite);
        sprite.setPosition(adjustedSpawn.x, adjustedSpawn.y);

        // Direction from first to second waypoint
        Vector2 direction = new Vector2(path.get(1)).sub(path.get(0)).nor();

        enemy.add(new PositionComponent(adjustedSpawn.x, adjustedSpawn.y, spriteComp));
        enemy.add(spriteComp);
        enemy.add(new DirectionComponent(direction));
        enemy.add(new VelocityComponent(speed));
        enemy.add(new WaypointComponent(path));
        enemy.add(new HealthComponent(health));
        enemy.add(new EnemyComponent());
        enemy.add(new HitboxComponent(20f)); // Adjust radius as needed

        return enemy;
    }
}
