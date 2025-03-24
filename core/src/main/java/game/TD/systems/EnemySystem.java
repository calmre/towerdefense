package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import game.TD.components.PositionComponent;
import game.TD.components.WaypointComponent;

public class EnemySystem extends EntitySystem {
    private static final float RIGHT_BOUND = 1500; // Adjust according to your map

    @Override
    public void update(float deltaTime) {
        ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(Family.all(PositionComponent.class, WaypointComponent.class).get());

        for (Entity enemy : enemies) {
            PositionComponent position = enemy.getComponent(PositionComponent.class);
            WaypointComponent waypoint = enemy.getComponent(WaypointComponent.class);

            // Remove if enemy has reached the last waypoint
            if (waypoint.currentIndex >= waypoint.waypoints.size()) {
                getEngine().removeEntity(enemy);
            }
        }
    }
}
