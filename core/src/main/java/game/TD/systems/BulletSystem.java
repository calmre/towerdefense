package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.Main;
import game.TD.components.*;

public class BulletSystem extends EntitySystem {
    private ImmutableArray<Entity> bullets;

    @Override
    public void addedToEngine(Engine engine) {
        bullets = engine.getEntitiesFor(Family.all(BulletComponent.class, PositionComponent.class, VelocityComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        for (int i = 0; i < bullets.size(); i++) {
            Entity bullet = bullets.get(i);
            PositionComponent pos = bullet.getComponent(PositionComponent.class);
            VelocityComponent vel = bullet.getComponent(VelocityComponent.class);
            DirectionComponent dir = bullet.getComponent(DirectionComponent.class);

            if (dir == null || pos == null || vel == null) continue;

            // Move bullet in the given direction
            pos.position.add(dir.direction.x * vel.speed * deltaTime,
                dir.direction.y * vel.speed * deltaTime);

            // Check if bullet is out of bounds
            if (isOffScreen(pos.position)) {
                getEngine().removeEntity(bullet); // Remove bullet when it goes out of bounds
            }

        }
    }

    // Helper method to check if the bullet is out of bounds
    private boolean isOffScreen(Vector2 position) {
        return position.x < 0 || position.x > Main.WORLD_WIDTH ||
            position.y < 0 || position.y > Main.WORLD_HEIGHT;
    }

    /* boolean isDropped(Vector2 position){
        return
    }*/

}
