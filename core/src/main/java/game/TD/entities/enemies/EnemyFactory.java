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

    //private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/towers.atlas"));

    private static final Texture ENEMY_TEXTURE = new Texture("entity/beetle_enemy.png");

    public static Entity createBasicEnemy(EnemyType enemyType, float x, float y, List<Vector2> waypoints) {
        TextureRegion enemyRegion;
        float health = 1;
        float speed = 100;
    /*
        switch (enemyType) {
            case BASIC:
                enemyRegion = ATLAS.findRegion("row-1-column-1");
                float health = 0;
                float speed = 0;
                break;
            case GRUNT:
                enemyRegion = ATLAS.findRegion("sniper_tower");
                float health = 0;
            float speed = 0;
                break;
            case FAST:
                enemyRegion = ATLAS.findRegion("cannon_tower");
                float health = 0;
            float speed = 0;
                break;
            default:
                throw new IllegalArgumentException("Unknown Tower Type!");
        }
        */


        Entity enemy = new Entity();
        enemy.add(new PositionComponent(x, y));
        enemy.add(new VelocityComponent(speed));
        enemy.add(new WaypointComponent(waypoints));
        enemy.add(new SpriteComponent(new Sprite(ENEMY_TEXTURE)));



        return enemy;
    }
}
