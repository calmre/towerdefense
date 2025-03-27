package game.TD.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;

public class TowerTrackingSystem extends EntitySystem {
    private ImmutableArray<Entity> towerEntities,bullets;
    private ImmutableArray<Entity> enemyEntities;

    @Override
    public void addedToEngine(Engine engine) {
        // Get all towers
        towerEntities = engine.getEntitiesFor(Family.all(PositionComponent.class, TowerComponent.class, DirectionComponent.class, SpriteComponent.class).get());
        // Get all enemies
        enemyEntities = engine.getEntitiesFor(Family.all(PositionComponent.class, EnemyComponent.class).get()); // 🔥 Only get actual enemies
        
        bullets = engine.getEntitiesFor(Family.all(PositionComponent.class, BulletComponent.class,DirectionComponent.class, SpriteComponent.class).get()); // 🔥 Only get actual enemies

    }

    @Override
    public void update(float deltaTime) {
        
        for (Entity tower : towerEntities) {
            Entity frontmostEnemy = getFrontmostEnemy(tower, enemyEntities);
            TowerComponent towerComp = tower.getComponent(TowerComponent.class);
            float fireTimer = towerComp.fireTimer;
            float fireRate = towerComp.fireRate;
            fireTimer += deltaTime;
            
            if(frontmostEnemy!=null&& fireTimer>= fireRate){
                shoot(tower,frontmostEnemy);
                fireTimer = 0;
            }
            
        }

    }
    
    
    private void shoot(Entity tower,Entity frontmostEnemy){
        
        rotateTowerToEnemy(tower, frontmostEnemy);


    }

    private Entity getFrontmostEnemy(Entity tower, ImmutableArray<Entity> enemies) {
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);

        if (towerPos == null || towerComp == null) return null;

        float maxDistance = towerComp.range;
        Entity frontmostEnemy = null;
        float minY = Float.MAX_VALUE;

        for (Entity enemy : enemies) {
            PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
            if (enemyPos == null) continue; // Skip if no position component

            float distance = towerPos.position.dst(enemyPos.position);

            // ✅ Log enemy position and distance

            if (distance > maxDistance) {
                continue; // Skip this enemy
            }

            // 🏹 Enemy is within range, check if it's the frontmost
            if (frontmostEnemy == null || enemyPos.position.y < minY) {
                minY = enemyPos.position.y;
                frontmostEnemy = enemy;
            }
        }

        return frontmostEnemy;
    }


    private void rotateTowerToEnemy(Entity tower, Entity frontmostEnemy) {
        SpriteComponent spriteComp = tower.getComponent(SpriteComponent.class);

        if (spriteComp == null) return;

        if (frontmostEnemy == null) {
            spriteComp.sprite.setRotation(0); // Ensure idle sprite faces up
            return;
        }


        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        PositionComponent enemyPos = frontmostEnemy.getComponent(PositionComponent.class);
        DirectionComponent direction = tower.getComponent(DirectionComponent.class);

        if (towerPos != null && enemyPos != null && direction != null) {
            // Calculate direction to enemy
            direction.direction.set(enemyPos.position).sub(towerPos.position).nor();

            // Convert direction vector to angle
            float angle = direction.direction.angleDeg() - 90; // Adjust to match the sprite’s natural downward orientation

            // Set rotation
            spriteComp.sprite.setOriginCenter();
            spriteComp.sprite.setRotation(angle);
        }
    }




}
