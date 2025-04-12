package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.projectiles.BulletFactory;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;
import game.TD.utils.ShotIDGenerator;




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
        switch(towerComp.type) {
            case AOE:
                thump(tower, towerComp.bombRadius, towerComp.bombDamage);
                break;
            case SNIPER:
                rotateTowerToEnemy(tower, targetEnemy);
                snipe(targetEnemy,towerComp);
            default:
                rotateTowerToEnemy(tower, targetEnemy);
                fireAtEnemy(tower, targetEnemy, towerComp);
        }


    }

    private void rotateTowerToEnemy(Entity tower, Entity targetEnemy) {

        SpriteComponent TspriteComp = tower.getComponent(SpriteComponent.class);
        SpriteComponent EspriteComp = targetEnemy.getComponent(SpriteComponent.class);
        DirectionComponent direction = tower.getComponent(DirectionComponent.class);
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        PositionComponent enemyPos = targetEnemy.getComponent(PositionComponent.class);
        VelocityComponent enemyVel = targetEnemy.getComponent(VelocityComponent.class);
        DirectionComponent enemyDir = targetEnemy.getComponent(DirectionComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        if (TspriteComp == null || EspriteComp == null || direction == null || towerPos == null || enemyPos == null || enemyVel == null || enemyDir == null) return;



        Vector2 predictedPos = predictEnemyPosition(calculateCenter(towerPos,TspriteComp), calculateCenter(enemyPos,EspriteComp), enemyVel, enemyDir);
        float angle = calculateRotationAngle(calculateCenter(towerPos,TspriteComp), predictedPos, direction);

        TspriteComp.sprite.setOriginCenter();
        TspriteComp.sprite.setRotation(angle);


    }


    private float calculateRotationAngle(Vector2 towerPos, Vector2 predictedPos, DirectionComponent direction) {
        direction.direction.set(predictedPos).sub(towerPos).nor();
        return direction.direction.angleDeg() - 90;
    }


    private void fireAtEnemy(Entity tower, Entity targetEnemy, TowerComponent towerComp) {
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        SpriteComponent TspriteComp = tower.getComponent(SpriteComponent.class);
        SpriteComponent EspriteComp = targetEnemy.getComponent(SpriteComponent.class);

        DirectionComponent towerDir = tower.getComponent(DirectionComponent.class);
        PositionComponent enemyPos = targetEnemy.getComponent(PositionComponent.class);
        VelocityComponent enemyVel = targetEnemy.getComponent(VelocityComponent.class);
        DirectionComponent enemyDir = targetEnemy.getComponent(DirectionComponent.class);

        if (towerPos == null || TspriteComp == null || EspriteComp == null || towerDir == null || enemyPos == null || enemyVel == null || enemyDir == null) return;
        Vector2 towerCenter = calculateCenter(towerPos,TspriteComp);
        Vector2 enemyCenter = calculateCenter(enemyPos,EspriteComp);

/*        Vector2 toEnemy = new Vector2(enemyCenter).sub(towerCenter);
        float distance = toEnemy.len();
        float timeToTarget = distance / BULLET_SPEED;
        Vector2 predictedPos = new Vector2(enemyCenter).add(
            new Vector2(enemyDir.direction).scl(enemyVel.speed * timeToTarget)
        );*/

        // Recalculate bullet direction
        Vector2 bulletDir = new Vector2(enemyCenter).sub(towerCenter).nor();

        float halfHeight = TspriteComp.sprite.getHeight()/2f;


        Vector2 barrelTip = new Vector2(towerPos.position).add(
            new Vector2(25f, halfHeight+15).rotateDeg(TspriteComp.sprite.getRotation())
        );

        TowerStats stats = TowerUpgradeTable.getStats(towerComp.type, towerComp.level);
        int bulletCount = stats.bulletCount;
        float spread = 10f; // degrees

        for (int i = 0; i < bulletCount; i++) {
            float angleOffset = (i - (bulletCount - 1) / 2f) * spread;

            Vector2 spreadDir = new Vector2(bulletDir).nor().setAngleDeg(bulletDir.angleDeg() + angleOffset);

            float spacing = 20f; // tweak this value as needed
            float offsetIndex = i - (bulletCount - 1) / 2f; // centers around 0
            Vector2 lateralOffset = new Vector2(-bulletDir.y, bulletDir.x).nor().scl(offsetIndex * spacing);

            Vector2 spawnPos = new Vector2(barrelTip).add(lateralOffset);

            int shotID = ShotIDGenerator.generateShotID();
            Entity bullet = BulletFactory.createBullets(
                spawnPos.x, spawnPos.y,
                BULLET_SPEED, spreadDir,
                towerComp.type, towerComp.level,
                shotID
            );

            getEngine().addEntity(bullet);
        }


        towerComp.resetFireTimer();
    }

    private void snipe(Entity targetEnemy,TowerComponent towerComp){
        HealthComponent enemyHealth = targetEnemy.getComponent(HealthComponent.class);

        if(targetEnemy == null) return;

        enemyHealth.takeDamage(towerComp.damage);
        if (enemyHealth.isDead) {
            getEngine().removeEntity(targetEnemy);
        }

        towerComp.resetFireTimer();

    }

    private void thump(Entity tower, float explosionRadius, int explosionDamage) {
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        SpriteComponent TspriteComp = tower.getComponent(SpriteComponent.class);

        // Adjust explosion center for collision detection
        Vector2 explosionCenter = towerPos.position.cpy().add(TspriteComp.sprite.getWidth() / 2f, TspriteComp.sprite.getHeight() / 2f);

        // Create explosion effect (visual representation)
        Entity explosion = new Entity();
        explosion.add(new ExplosionEffectComponent(explosionCenter, explosionRadius));
        getEngine().addEntity(explosion);

        // Process enemies
        ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(Family.all(PositionComponent.class, EnemyComponent.class).get());
        for (Entity enemy : enemies) {
            PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
            SpriteComponent EspriteComp = enemy.getComponent(SpriteComponent.class);
            HealthComponent enemyHealth = enemy.getComponent(HealthComponent.class);

            Vector2 enemyCenter = calculateCenter(enemyPos,EspriteComp);

            if (enemyCenter != null && enemyHealth != null) {
                // Check for explosion impact (collision detection)
                float distance = explosionCenter.dst(enemyCenter);

                if (distance <= explosionRadius) {
                    enemyHealth.takeDamage(explosionDamage);
                    if (enemyHealth.isDead) {
                        getEngine().removeEntity(enemy);
                    }
                }
            }
        }

        towerComp.resetFireTimer();
    }






    private Vector2 predictEnemyPosition(Vector2 towerPos, Vector2 enemyPos,
                                         VelocityComponent enemyVel, DirectionComponent enemyDir) {
        float distance = new Vector2(enemyPos).dst(towerPos);
        float timeToTarget = distance / BULLET_SPEED;
        return new Vector2(enemyPos).add(new Vector2(enemyDir.direction).scl(enemyVel.speed * timeToTarget));
    }

    private Vector2 calculateCenter(PositionComponent entityPos,SpriteComponent spriteComp){
        float width = spriteComp.sprite.getWidth();
        float height = spriteComp.sprite.getHeight();
        return entityPos.position.cpy().add(width/2,height/2);
    }

}
