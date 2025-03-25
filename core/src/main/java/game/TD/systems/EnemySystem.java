package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.PositionComponent;
import game.TD.components.VelocityComponent;
import game.TD.components.WaypointComponent;

public class EnemySystem extends EntitySystem {

    @Override
    public void update(float deltaTime) {
        ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(
            Family.all(PositionComponent.class, WaypointComponent.class, VelocityComponent.class).get()
        );

        for (Entity enemy : enemies) {
            PositionComponent position = enemy.getComponent(PositionComponent.class);
            WaypointComponent waypoint = enemy.getComponent(WaypointComponent.class);
            VelocityComponent velocity = enemy.getComponent(VelocityComponent.class);

            // Check if enemy has reached the last waypoint
            if (waypoint.currentIndex >= waypoint.waypoints.size()) {
                getEngine().removeEntity(enemy);
                continue;
            }

            // Get current target waypoint
            Vector2 target = waypoint.waypoints.get(waypoint.currentIndex);

            // Compute movement vector
            Vector2 direction = new Vector2(target.x - position.position.x, target.y - position.position.y);
            float distance = direction.len();

            // Move enemy towards the target
            if (distance > velocity.speed * deltaTime) {
                direction.nor().scl(velocity.speed * deltaTime);
                position.position.add(direction);  // Apply movement to Vector2 position
            } else {
                // Snap enemy to waypoint and move to the next one
                position.position.set(target);
                waypoint.currentIndex++;
            }
        }
    }
}
