package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.enemies.EnemyFactory;
import game.TD.event.EnemyEndEvent;

public class WaypointSystem extends EntitySystem {
    private final ComponentMapper<PositionComponent> positionMapper = ComponentMapper.getFor(PositionComponent.class);
    private final ComponentMapper<VelocityComponent> velocityMapper = ComponentMapper.getFor(VelocityComponent.class);
    private final ComponentMapper<WaypointComponent> waypointMapper = ComponentMapper.getFor(WaypointComponent.class);
    private final ComponentMapper<DirectionComponent> directionMapper = ComponentMapper.getFor(DirectionComponent.class);
    private final ComponentMapper<SpriteComponent> spriteMapper = ComponentMapper.getFor(SpriteComponent.class);
    private final ComponentMapper<HealthComponent> healthMapper = ComponentMapper.getFor(HealthComponent.class);
    private static final float REACH_THRESHOLD = 1f;
    private EnemyFactory enemyFactory;


    public void setEnemyFactory(EnemyFactory enemyFactory){
        this.enemyFactory = enemyFactory;
    }
    @Override
    public void update(float deltaTime) {

        ImmutableArray<Entity> entities = getEngine().getEntitiesFor(
            Family.all(PositionComponent.class, VelocityComponent.class, WaypointComponent.class,
                DirectionComponent.class, SpriteComponent.class, HealthComponent.class).get()
        );

        for (Entity entity : entities) {
            PositionComponent position = positionMapper.get(entity);
            VelocityComponent velocity = velocityMapper.get(entity);
            WaypointComponent waypoint = waypointMapper.get(entity);
            DirectionComponent direction = directionMapper.get(entity);
            SpriteComponent spriteComp = spriteMapper.get(entity);
            HealthComponent hc = healthMapper.get(entity);

            velocity.speed = velocity.originalSpeed;


            Sprite sprite = spriteComp.sprite;
            float halfWidth = sprite.getWidth() / 2f;
            float halfHeight = sprite.getHeight() / 2f;

            Vector2 currentTarget = waypoint.getCurrentTarget();
            if (currentTarget == null) continue;

            Vector2 centerPos = position.position.cpy().add(halfWidth, halfHeight);
            Vector2 toTarget = currentTarget.cpy().sub(centerPos);
            float distanceToTarget = toTarget.len();

            // Only recalculate direction if needed
            if (distanceToTarget > REACH_THRESHOLD) {
                Vector2 normalized = toTarget.scl(1f / distanceToTarget); // faster than .nor()
                direction.direction.set(normalized);

                // Move based on remaining distance or speed
                float moveDistance = velocity.speed * deltaTime;

                if (moveDistance >= distanceToTarget) {
                    // Snap to target
                    Vector2 snapPos = currentTarget.cpy().sub(halfWidth, halfHeight); // account for sprite origin
                    position.position.set(snapPos);
                    waypoint.advanceToNextWaypoint();
                } else {
                    // Regular movement
                    position.position.mulAdd(normalized, moveDistance);
                }

                sprite.setPosition(position.position.x, position.position.y);
            } else {
                // Close enough — snap and advance
                Vector2 snapPos = currentTarget.cpy().sub(halfWidth, halfHeight);
                position.position.set(snapPos);
                sprite.setPosition(snapPos.x, snapPos.y);

                if (!waypoint.advanceToNextWaypoint()) {
                    PlayerSystem playerSystem = getEngine().getSystem(PlayerSystem.class);
                    if(playerSystem!=null){
                        playerSystem.onEnemyEnd(new EnemyEndEvent(hc.health));
                    }
                    getEngine().removeEntity(entity);
                    enemyFactory.freeEnemy(entity);
                }
            }
        }

    }

}
