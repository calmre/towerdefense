package game.TD.entities.enemies;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import game.TD.components.*;
import game.TD.waves.WaveData;

import java.util.List;
import java.util.stream.Collectors;

public class EnemyFactory {
    private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/enemy.atlas"));

    public static Entity createEnemy(String enemyType, List<Vector2> path) {
        TextureRegion texture;

        float health, speed;

        switch (enemyType) {
            case "BASIC":
                texture = ATLAS.findRegion("worm");
                health = 1;
                speed = 50;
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
        enemy.add(new PositionComponent(path.get(0).x, path.get(0).y)); // Start at first waypoint
        Vector2 direction = new Vector2(path.get(1)).sub(path.get(0)).nor();// Start at first waypoint
        enemy.add(new DirectionComponent(direction)); // Normalize direction
        enemy.add(new VelocityComponent(speed));
        enemy.add(new WaypointComponent(path));
        enemy.add(new HealthComponent(health));
        enemy.add(new EnemyComponent());
        enemy.add(new SpriteComponent(new Sprite(texture)));
        enemy.add(new HitboxComponent(20f)); // 20f radius, adjust per enemy type

        return enemy;
    }

}
