package game.TD.entities.enemies;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.waves.WaveData;

import java.util.List;
import java.util.stream.Collectors;

public class EnemyFactory {
    private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/enemy.atlas"));

    public static Entity createEnemy(String enemyType, List<Vector2> path) {
        TextureRegion texture = getEnemyTexture(enemyType);
        Waypoints assignedPath = getWaypointForType(enemyType);
        float health, speed;

        switch (enemyType) {
            case "BASIC":
                texture = ATLAS.findRegion("worm");
                health = 1;
                speed = 150;
                break;
            case "GRUNT":
                texture = ATLAS.findRegion("crab");
                health = 1;
                speed = 100;
                break;
            case "FAST":
                texture = ATLAS.findRegion("beetle");
                health = 1;
                speed = 200;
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
        enemy.add(new EnemyComponent(health));
        enemy.add(new SpriteComponent(new Sprite(texture)));

        return enemy;
    }

    private static TextureRegion getEnemyTexture(String type) {
        switch (type) {
            case "BASIC": return ATLAS.findRegion("worm");
            case "GRUNT": return ATLAS.findRegion("crab");
            case "FAST": return ATLAS.findRegion("beetle");
            default: throw new IllegalArgumentException("Unknown enemy type: " + type);
        }
    }

    private static Waypoints getWaypointForType(String type) {
        switch (type) {
            case "BASIC": return Waypoints.PATH_ONE;
            case "GRUNT": return Waypoints.PATH_TWO;
            case "FAST": return Waypoints.PATH_ONE;
            default: throw new IllegalArgumentException("Unknown enemy type: " + type);
        }
    }
}
