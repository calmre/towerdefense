package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;

public class BulletSystem extends EntitySystem {
    private ImmutableArray<Entity> bullets;

    @Override
    public void addedToEngine(Engine engine) {
        bullets = engine.getEntitiesFor(Family.all(BulletComponent.class, PositionComponent.class, VelocityComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        for (Entity bullet : bullets) {
            PositionComponent pos = bullet.getComponent(PositionComponent.class);
            VelocityComponent vel = bullet.getComponent(VelocityComponent.class);
            DirectionComponent dir = bullet.getComponent(DirectionComponent.class); // Ensure bullets have direction

            if (dir == null) continue; // Avoid null direction errors

            // Move bullet in the given direction
            pos.position.add(dir.direction.x * vel.speed * deltaTime,
                dir.direction.y * vel.speed * deltaTime);
        }
    }
}
