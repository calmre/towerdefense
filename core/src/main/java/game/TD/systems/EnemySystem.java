/*package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.PositionComponent;
import game.TD.components.SpriteComponent;
import game.TD.components.VelocityComponent;
import game.TD.components.WaypointComponent;

public class EnemySystem extends EntitySystem {

    @Override
    public void update(float deltaTime) {
        ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(
            Family.all(PositionComponent.class, WaypointComponent.class, VelocityComponent.class
            , SpriteComponent.class).get()
        );

        for (Entity enemy : enemies) {
            PositionComponent position = enemy.getComponent(PositionComponent.class);
            WaypointComponent waypoint = enemy.getComponent(WaypointComponent.class);
            VelocityComponent velocity = enemy.getComponent(VelocityComponent.class);
            SpriteComponent sprite = enemy.getComponent(SpriteComponent.class);
            Vector2 enemyCenter = position.position.cpy().add(sprite.sprite.getWidth()/2,sprite.sprite.getHeight()/2);

            // Check if enemy has reached the last waypoint
            if (waypoint.currentIndex >= waypoint.waypoints.size()) {
                getEngine().removeEntity(enemy);
                continue;
            }

            // Get current target waypoint
            Vector2 target = waypoint.waypoints.get(waypoint.currentIndex);

            // Compute movement vector
            Vector2 direction = new Vector2(target.x - enemyCenter.x, target.y - enemyCenter.y);
            float distance = direction.len();

            // Move enemy towards the target
            if (distance > velocity.speed * deltaTime) {
                direction.nor().scl(velocity.speed * deltaTime);
                enemyCenter.add(direction);  // Apply movement to Vector2 position
            } else {
                // Snap enemy to waypoint and move to the next one
                enemyCenter.set(target);
                waypoint.currentIndex++;
            }
        }
    }
}*/
