package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.projectiles.BulletFactory;

public class ShootingSystem extends EntitySystem {
    private static final float BULLET_SPEED = 1000f;
    private ImmutableArray<Entity> towers;
    private final TowerTrackingSystem towerTrackingSystem;

    public ShootingSystem(TowerTrackingSystem towerTrackingSystem) {
        this.towerTrackingSystem = towerTrackingSystem;
    }

    @Override
    public void addedToEngine(Engine engine) {
        updateEntities(engine);
    }

    private void updateEntities(Engine engine) {
        towers = engine.getEntitiesFor(Family.all(TowerComponent.class, PositionComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        if (towers == null || towers.size() == 0) return;

        // Fetch fresh enemies every frame
        ImmutableArray<Entity> enemies = towerTrackingSystem.getEngine().getEntitiesFor(
            Family.all(PositionComponent.class, EnemyComponent.class).get()
        );

        if (enemies.size() == 0) return;

        for (Entity tower : towers) {
            processTower(tower, deltaTime, enemies);
        }
    }

    private void processTower(Entity tower, float deltaTime, ImmutableArray<Entity> enemies) {
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);

        if (towerPos == null || towerComp == null) return;

        towerComp.updateFireTimer(deltaTime);
        if (!towerComp.canFire()) return;

        // Ensure tower has an up-to-date target
        towerTrackingSystem.updateTowerTarget(tower, enemies);
        Entity targetEnemy = towerComp.getTargetEnemy();
        if (targetEnemy == null) return;

        rotateTowerToEnemy(tower, targetEnemy);
        fireAtEnemy(towerPos, targetEnemy, towerComp);
    }

    private void rotateTowerToEnemy(Entity tower, Entity targetEnemy) {
        SpriteComponent spriteComp = tower.getComponent(SpriteComponent.class);
        DirectionComponent direction = tower.getComponent(DirectionComponent.class);
        PositionComponent enemyPos = targetEnemy.getComponent(PositionComponent.class);

        if (spriteComp == null || direction == null || enemyPos == null) return;

        float angle = calculateRotationAngle(tower, enemyPos);
        spriteComp.sprite.setOriginCenter();
        spriteComp.sprite.setRotation(angle);
    }

    private float calculateRotationAngle(Entity tower, PositionComponent enemyPos) {
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        DirectionComponent direction = tower.getComponent(DirectionComponent.class);

        if (towerPos == null || direction == null || enemyPos == null) return 0;

        direction.direction.set(enemyPos.position).sub(towerPos.position).nor();
        return direction.direction.angleDeg() - 90;
    }

    private void fireAtEnemy(PositionComponent towerPos, Entity targetEnemy, TowerComponent towerComp) {
    	VelocityComponent enemyVel = targetEnemy.getComponent(VelocityComponent.class);
        PositionComponent enemyPos = targetEnemy.getComponent(PositionComponent.class);
        DirectionComponent target = targetEnemy.getComponent(DirectionComponent.class);
        
        if (enemyPos == null || enemyVel == null|| target == null) return;
        
        
        Vector2 enemyDir = target.direction;
        float enemySpeed = enemyVel.speed;
        
        Vector2 toEnemy = new Vector2(enemyPos.position).sub(towerPos.position);
        float distance = toEnemy.len();
        float timeToTarget = distance / BULLET_SPEED;

        Vector2 predictedPos = new Vector2(enemyPos.position).add(enemyDir.scl(enemySpeed*timeToTarget));
        Vector2 bulletDir = new Vector2(predictedPos).sub(towerPos.position).nor();

        Entity bullet = BulletFactory.createBullet(
            towerPos.position.x, towerPos.position.y, BULLET_SPEED, bulletDir, towerComp.getRange()
        );

        getEngine().addEntity(bullet);
        towerComp.resetFireTimer();
    }
}
