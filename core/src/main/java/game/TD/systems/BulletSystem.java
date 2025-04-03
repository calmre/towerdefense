package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;

public class BulletSystem extends EntitySystem {
    private ImmutableArray<Entity> bullets;
    private ImmutableArray<Entity> enemies;

    @Override
    public void addedToEngine(Engine engine) {
        bullets = engine.getEntitiesFor(Family.all(BulletComponent.class, PositionComponent.class, VelocityComponent.class).get());
        enemies = engine.getEntitiesFor(Family.all(EnemyComponent.class, PositionComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        Engine engine = getEngine();

        for (Entity bullet : bullets) {
            PositionComponent bulletPos = bullet.getComponent(PositionComponent.class);
            BulletComponent bulletComp = bullet.getComponent(BulletComponent.class);
            VelocityComponent vel = bullet.getComponent(VelocityComponent.class);
            DirectionComponent dir = bullet.getComponent(DirectionComponent.class);

            if (bulletPos == null || vel == null || dir == null || bulletComp == null) continue;

            // Move bullet
            bulletPos.position.add(dir.direction.x * vel.speed * deltaTime,
                dir.direction.y * vel.speed * deltaTime);

            // Check for collisions with enemies
            for (Entity enemy : enemies) {
                if (checkCollision(bullet, enemy)) {
                    applyDamage(enemy, bulletComp.damage);
                    engine.removeEntity(bullet); // Destroy bullet on hit
                    break; // Exit loop since bullet is destroyed
                }
            }

            // Remove bullet if out of range
            if (isOutOfRange(bulletPos.position, bulletComp)) {
                engine.removeEntity(bullet);
            }
        }
    }

    private boolean checkCollision(Entity bullet, Entity enemy) {
        PositionComponent bulletPos = bullet.getComponent(PositionComponent.class);
        PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);

        if (bulletPos == null || enemyPos == null) return false;

        float collisionRadius = 50f; // Adjust based on enemy/bullet size
        return bulletPos.position.dst(enemyPos.position) <= collisionRadius;
    }

    private void applyDamage(Entity enemy, float damage) {
        EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);
        float health = enemyComp.health;
        if (health != 0) {
            health -= damage;

            if (health <= 0) {
                getEngine().removeEntity(enemy); // Kill enemy
            }
        }
    }


    private boolean isOutOfRange(Vector2 currentPos, BulletComponent bulletComp) {
        return currentPos.dst(bulletComp.startPosition) > bulletComp.maxRange;
    }
}
