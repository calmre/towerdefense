package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.projectiles.BulletFactory;

public class ShootingSystem extends EntitySystem {
    private static final float BULLET_SPEED = 300f; // Move speed for bullets

    @Override
    public void update(float deltaTime) {
        Engine engine = getEngine(); // Get engine reference

        // Dynamically get entities to ensure newly spawned enemies/towers are included
        ImmutableArray<Entity> towers = engine.getEntitiesFor(Family.all(TowerComponent.class, PositionComponent.class).get());
        ImmutableArray<Entity> enemies = engine.getEntitiesFor(Family.all(EnemyComponent.class, PositionComponent.class).get());

        for (Entity tower : towers) {
            PositionComponent towerPos = tower.getComponent(PositionComponent.class);
            TowerComponent towerComp = tower.getComponent(TowerComponent.class);

            // Fire cooldown
            towerComp.fireTimer += deltaTime;
            if (towerComp.fireTimer < towerComp.fireRate) continue;

            // Find the first enemy in range
            for (Entity enemy : enemies) {
                PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);

                Vector2 towerPosition = towerPos.position;
                Vector2 enemyPosition = enemyPos.position;
                Vector2 direction = new Vector2(enemyPosition).sub(towerPosition).nor(); // Normalize

                float distance = towerPosition.dst(enemyPosition);
                if (distance <= towerComp.range) {
                    Entity bullet = BulletFactory.createBullet(
                        towerPos.position.x, towerPos.position.y,
                        BULLET_SPEED, direction // Pass speed + direction
                    );
                    engine.addEntity(bullet);
                    towerComp.fireTimer = 0; // Reset fire timer
                    break; // Only shoot one bullet per cycle
                }
            }
        }
    }
}
