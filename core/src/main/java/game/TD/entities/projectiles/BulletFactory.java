package game.TD.entities.projectiles;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;

public class BulletFactory {

    private static final Texture BULLET_TEXTURE = new Texture("towers/tower_bullet.png"); // Load your bullet texture
    public static Entity createBullet(float x, float y, float speed, Vector2 direction,float towerRange) {
        Vector2 startingPosition = new Vector2(x, y);

        Entity bullet = new Entity();

        bullet.add(new PositionComponent(x, y));
        bullet.add(new VelocityComponent(speed)); // Only scalar speed
        bullet.add(new DirectionComponent(direction.nor())); // Normalize direction
        bullet.add(new BulletComponent(startingPosition,towerRange* 1.15f));


        Sprite sprite = new Sprite(BULLET_TEXTURE);
        sprite.setSize(50, 50); // Adjust size as needed
        sprite.setOriginCenter();
        sprite.setRotation(direction.angleDeg() - 90); // Rotate bullet in the right direction
        bullet.add(new SpriteComponent(sprite));

        return bullet;
    }
}
