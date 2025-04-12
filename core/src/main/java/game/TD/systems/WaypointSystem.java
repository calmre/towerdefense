package game.TD.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.ashley.utils.ImmutableArray;
import game.TD.components.*;

public class WaypointSystem extends EntitySystem {
    private final ComponentMapper<PositionComponent> positionMapper = ComponentMapper.getFor(PositionComponent.class);
    private final ComponentMapper<VelocityComponent> velocityMapper = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<WaypointComponent> waypointMapper = ComponentMapper.getFor(WaypointComponent.class);
    private final ComponentMapper<DirectionComponent> directionMapper = ComponentMapper.getFor(DirectionComponent.class);

    private static final float REACH_THRESHOLD = 1f; // Distance to consider waypoint reached

    @Override
    public void update(float deltaTime) {
        ImmutableArray<Entity> entities = getEngine().getEntitiesFor(
            Family.all(PositionComponent.class, VelocityComponent.class, WaypointComponent.class, DirectionComponent.class).get()
        );

        for (Entity entity : entities) {
            PositionComponent pos = positionMapper.get(entity);
            VelocityComponent velocity = velocityMapper.get(entity);
            WaypointComponent waypoint = waypointMapper.get(entity);
            DirectionComponent direction = directionMapper.get(entity);

            if (waypoint == null || pos == null || velocity == null || direction == null) continue;

            Vector2 target = waypoint.getCurrentTarget();
            if (target == null) continue; // No more waypoints

            // Update direction based on current position and target
            direction.direction.set(target).sub(pos.position).nor();

            // Apply movement using direction and speed
            pos.position.x += direction.direction.x * velocity.speed * deltaTime;
            pos.position.y += direction.direction.y * velocity.speed * deltaTime;

            // Check if enemy reached the current waypoint
            if (pos.position.epsilonEquals(target, REACH_THRESHOLD)) {
                boolean advanced = waypoint.advanceToNextWaypoint();
                if (!advanced) {
                    //BaseComponent base = ...; // however you manage base health
                    //base.health -= 1;

                    // Enemy reached final waypoint
                    getEngine().removeEntity(entity); // Despawn
                }
            }
        }
    }
}
