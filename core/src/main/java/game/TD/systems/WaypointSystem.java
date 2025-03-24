package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.PositionComponent;
import game.TD.components.VelocityComponent;
import game.TD.components.WaypointComponent;

public class WaypointSystem extends EntitySystem {
    private ImmutableArray<Entity> entities;

    @Override
    public void addedToEngine(Engine engine) {
        entities = engine.getEntitiesFor(Family.all(PositionComponent.class, VelocityComponent.class, WaypointComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        for (Entity entity : entities) {
            PositionComponent position = entity.getComponent(PositionComponent.class);
            VelocityComponent velocity = entity.getComponent(VelocityComponent.class);
            WaypointComponent waypoint = entity.getComponent(WaypointComponent.class);

            if (waypoint.currentIndex >= waypoint.waypoints.size()) {
                getEngine().removeEntity(entity); // Remove enemy when it reaches the last waypoint
                continue;
            }

            Vector2 target = waypoint.waypoints.get(waypoint.currentIndex);
            Vector2 currentPosition = position.position; // No need to create a new Vector2

            // Compute direction to the next waypoint
            Vector2 direction = target.cpy().sub(currentPosition).nor();

            // Move enemy
            currentPosition.add(direction.x * velocity.speed * deltaTime, direction.y * velocity.speed * deltaTime);

            // Check if enemy reached the waypoint **AFTER MOVING**
            if (currentPosition.dst2(target) < (5 * 5)) { // Squared distance check (faster)
                waypoint.currentIndex++; // Move to the next waypoint
            }
        }
    }
}
