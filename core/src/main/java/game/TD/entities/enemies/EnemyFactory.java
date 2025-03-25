package game.TD.entities.enemies;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.PositionComponent;
import game.TD.components.SpriteComponent;
import game.TD.components.VelocityComponent;
import game.TD.components.WaypointComponent;

import java.util.List;

public class EnemyFactory {

    //private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/enemies.atlas"));
    private static final Texture BASIC_TEXTURE = new Texture("entity/beetle_enemy.png");
    public static Entity createEnemy(EnemyType enemyType, float x, float y, List<Vector2> waypoints) {
        TextureRegion enemyRegion;
        float health;
        float speed;

        switch (enemyType) {
            case BASIC:
                //enemyRegion = ATLAS.findRegion("basic_enemy"); // Use correct atlas region name
                health = 100;
                speed = 50;
                break;
            case GRUNT:
                //enemyRegion = ATLAS.findRegion("grunt_enemy");
                health = 150;
                speed = 40;
                break;
            case FAST:
               //enemyRegion = ATLAS.findRegion("fast_enemy");
                health = 80;
                speed = 80;
                break;
            default:
                throw new IllegalArgumentException("Unknown Enemy Type!");
        }

        Entity enemy = new Entity();
        enemy.add(new PositionComponent(x, y));
        enemy.add(new VelocityComponent(speed));
        enemy.add(new WaypointComponent(waypoints));
        enemy.add(new SpriteComponent(new Sprite(BASIC_TEXTURE)));

        return enemy;
    }
}
