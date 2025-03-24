package game.TD.entities.projectiles;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;

public class BulletFactory {
    public static Entity createBullet(float x, float y, float speed, Vector2 direction) {
        Entity bullet = new Entity();

        bullet.add(new PositionComponent(x, y));
        bullet.add(new VelocityComponent(speed)); // Only scalar speed
        bullet.add(new DirectionComponent(direction.nor())); // Normalize direction
        bullet.add(new BulletComponent());

        return bullet;
    }
}
