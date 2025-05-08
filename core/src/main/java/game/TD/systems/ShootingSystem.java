package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import game.TD.UIManager;
import game.TD.components.*;
import game.TD.entities.enemies.EnemyFactory;
import game.TD.entities.enemies.EnemyTag;
import game.TD.entities.projectiles.BulletFactory;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;
import game.TD.event.EnemyDeathEvent;
import game.TD.utils.EnemyUtil;
import game.TD.utils.ShotIDGenerator;

import java.util.HashSet;
import java.util.Set;


public class ShootingSystem extends EntitySystem {
    private static final float BULLET_SPEED = 1000f;
    private ImmutableArray<Entity> towers,drones;
    private final TowerTrackingSystem towerTrackingSystem;
    private final Set<Entity> ricochetKilled = new HashSet<>(); // put this in your system class
    private UIManager uiManager;
    private BulletFactory bulletFactory;
    private EnemyFactory enemyFactory;


    public ShootingSystem(TowerTrackingSystem towerTrackingSystem, BulletFactory bulletFactory) {
        this.towerTrackingSystem = towerTrackingSystem;
        this.bulletFactory = bulletFactory;
    }
    public void setEnemyFactory(EnemyFactory enemyFactory){
        this.enemyFactory = enemyFactory;

    }

    @Override
    public void addedToEngine(Engine engine) {
        updateEntities(engine);
    }

    private void updateEntities(Engine engine) {
        towers = engine.getEntitiesFor(Family.all(TowerComponent.class, PositionComponent.class, SpriteComponent.class, DirectionComponent.class).get());
        drones = engine.getEntitiesFor(Family.all(DroneComponent.class).get());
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
            if(tower.getComponent(TowerComponent.class).type == TowerType.DEPLOYER) continue;
            if(tower.getComponent(TowerComponent.class).type == TowerType.BUFF) continue;
            processTower(tower, deltaTime, enemies);

        }
        if(drones == null) return;
        for (Entity drone : drones){
            processDrones(drone, deltaTime,enemies);
        }


    }

    private void processTower(Entity tower, float deltaTime, ImmutableArray<Entity> enemies) {
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);

        TowerStats stats = towerComp.stats;

        if (towerPos == null || towerComp == null) return;

        towerComp.updateFireTimer(deltaTime);

        if (!towerComp.canFire(stats.fireRate)) return;


        // Ensure tower has an up-to-date target
        towerTrackingSystem.updateTowerTarget(tower, enemies);

        Entity targetEnemy = towerComp.getTargetEnemy();

        if (targetEnemy == null){
            return;
        }
        switch(towerComp.type) {
            case AOE:
                thump(tower, stats.range, stats.bombDamage);
                break;
            case SNIPER:
                rotateTowerToEnemy(tower, targetEnemy);
                snipe(targetEnemy,towerComp);
                break;
            case LASER:
                rotateTowerToEnemy(tower,targetEnemy);
                laser(targetEnemy,tower);
                break;
            default:
                rotateTowerToEnemy(tower, targetEnemy);
                fireAtEnemy(tower, targetEnemy, towerComp,null);
        }
    }

    private void processDrones(Entity drone, float deltaTime, ImmutableArray<Entity> enemies) {
        PositionComponent towerPos = drone.getComponent(PositionComponent.class);
        ParentTowerComponent parent = drone.getComponent(ParentTowerComponent.class);
        DroneComponent droneComp = drone.getComponent(DroneComponent.class);
        TowerComponent towerComp = parent.parentTower.getComponent(TowerComponent.class);

        TowerStats stats = TowerUpgradeTable.getStats(towerComp.type,towerComp.level);

        if (towerPos == null || towerComp == null) return;

        droneComp.updateFireTimer(deltaTime);

        if (!droneComp.canFire(stats.fireRate)) return;

        // Ensure tower has an up-to-date target
        towerTrackingSystem.updateTowerTarget(drone, enemies);

        Entity targetEnemy = towerComp.getTargetEnemy();

        if (targetEnemy == null) return;
            rotateTowerToEnemy(drone, targetEnemy);
            fireAtEnemy(drone, targetEnemy, towerComp,droneComp);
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

        Vector2 predictedPos = predictEnemyPosition(towerPos.center, calculateCenter(enemyPos,EspriteComp), enemyVel, enemyDir);
        if(towerComp.type == TowerType.SNIPER){
            predictedPos = calculateCenter(enemyPos,EspriteComp);
        }
        float angle = calculateRotationAngle(towerPos.center, predictedPos, direction);
        TspriteComp.sprite.setOriginCenter();
        TspriteComp.sprite.setRotation(angle);


    }

    private float calculateRotationAngle(Vector2 towerPos, Vector2 predictedPos, DirectionComponent direction) {
        direction.direction.set(predictedPos).sub(towerPos).nor();
        return direction.direction.angleDeg()-90;
    }


    private void fireAtEnemy(Entity tower, Entity targetEnemy, TowerComponent towerComp, DroneComponent droneComp) {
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

        Vector2 toEnemy = new Vector2(enemyCenter).sub(towerCenter);
        float distance = toEnemy.len();
        float timeToTarget = distance / (BULLET_SPEED);
        Vector2 predictedPos = new Vector2(enemyCenter).add(
            new Vector2(enemyDir.direction).scl(enemyVel.speed * timeToTarget)
        );

        Vector2 bulletDir = new Vector2(predictedPos).sub(towerPos.center).nor();

        TowerStats stats = towerComp.stats;
        int bulletCount = stats.bulletCount;

        float spread = 10f; // degrees

        for (int i = 0; i < bulletCount; i++) {
            float angleOffset = (i - (bulletCount - 1) / 2f) * spread;

            Vector2 spreadDir = new Vector2(bulletDir).nor().setAngleDeg(bulletDir.angleDeg() + angleOffset);

            float spacing = 20f; // tweak this value as needed
            float offsetIndex = i - (bulletCount - 1) / 2f; // centers around 0
            Vector2 lateralOffset = new Vector2(-bulletDir.y, bulletDir.x).nor().scl(offsetIndex * spacing);

            Vector2 spawnPos = new Vector2(towerPos.center).add(lateralOffset);

            int shotID = ShotIDGenerator.generateShotID();

            Entity bullet = bulletFactory.obtainBullet( // note: bulletFactory is now an instance, not static
                spawnPos.x, spawnPos.y,
                BULLET_SPEED, spreadDir,
                stats,
                shotID
            );
            if (!getEngine().getEntities().contains(bullet, true)) {
                getEngine().addEntity(bullet);
            } else {
                Gdx.app.error("EntityAddError", "Tried to add an already registered bullet: " + bullet);
                throw new IllegalStateException("Duplicate bullet entity add!");
            }

            //getEngine().addEntity(bullet);

            bullet.getComponent(BulletComponent.class).towerEntity = tower;

            Gdx.app.log("BulletCheck","buletl shot by? "+bullet.getComponent(BulletComponent.class).towerEntity.getComponent(TowerComponent.class).type.toString());

        }
        if (droneComp != null){
            droneComp.resetFireTimer();
        }

        towerComp.resetFireTimer();
    }

    private void laser(Entity targetEnemy, Entity tower) {
        // --- COMPONENT FETCHING ---
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        SpriteComponent towerSprite = tower.getComponent(SpriteComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        DirectionComponent towerDir = tower.getComponent(DirectionComponent.class);

        PositionComponent enemyPos = targetEnemy.getComponent(PositionComponent.class);
        SpriteComponent enemySprite = targetEnemy.getComponent(SpriteComponent.class);
        VelocityComponent enemyVel = targetEnemy.getComponent(VelocityComponent.class);
        DirectionComponent enemyDir = targetEnemy.getComponent(DirectionComponent.class);
        TowerStats stats = towerComp.stats;

        if (towerPos == null || towerSprite == null || towerComp == null || towerDir == null ||
            enemyPos == null || enemySprite == null || enemyVel == null || enemyDir == null) return;

        // --- POSITION & AIMING CALCULATIONS ---
        Vector2 towerCenter = calculateCenter(towerPos, towerSprite);
        Vector2 enemyCenter = calculateCenter(enemyPos, enemySprite);

        Vector2 bulletDir = new Vector2(enemyCenter).sub(towerCenter).nor();
        float laserRange  = stats.range *1.15f;

        Entity laser = new Entity();
        laser.add(new LaserEffectComponent(towerCenter, bulletDir, laserRange, 1));
        getEngine().addEntity(laser);

        float beamThickness = 10f;
        float halfThickness = beamThickness / 2f;

        ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(
            Family.all(PositionComponent.class, SpriteComponent.class, HealthComponent.class, EnemyComponent.class).get()
        );


        for (Entity enemy : enemies) {
            PositionComponent ePos = enemy.getComponent(PositionComponent.class);
            SpriteComponent eSprite = enemy.getComponent(SpriteComponent.class);
            HealthComponent eHealth = enemy.getComponent(HealthComponent.class);
            HitboxComponent hitbox = enemy.getComponent(HitboxComponent.class);
            EnemyComponent eComp = enemy.getComponent(EnemyComponent.class);

            if (ePos == null || eSprite == null || eHealth == null || hitbox == null) continue;

            Vector2 currentEnemyCenter = calculateCenter(ePos, eSprite);
            Vector2 fromTipToEnemy = new Vector2(currentEnemyCenter).sub(towerCenter);

            float alongBeam = fromTipToEnemy.dot(bulletDir);
            float clampedDistance = MathUtils.clamp(alongBeam, 0f, laserRange);
            Vector2 closestPoint = towerCenter.cpy().add(bulletDir.cpy().scl(clampedDistance));

            if (alongBeam < 0) continue;

            float perpendicularDistance = currentEnemyCenter.dst(closestPoint);

            boolean isFlying = eComp.type.tags.contains(EnemyTag.FLYING);
            boolean isArmored = eComp.type.tags.contains(EnemyTag.ARMORED);

            if (perpendicularDistance <= halfThickness + hitbox.radius) {
                int damage = stats.damage;
                if(isArmored && !stats.canShootTank){
                    uiManager.showFloatingText("Blocked!",ePos.position.cpy().add(new Vector2(-70,20)),Color.ORANGE);
                    continue;
                }else if(isFlying && !stats.canShootAir){
                    continue;
                }
                eHealth.takeDamage(damage);
                eComp.hitFlashTimer = 0.2f;
                if (eHealth.isDead){
                    EnemyUtil.killEnemy(enemy, getEngine(), enemyFactory);
                }
            }
        }
        towerComp.resetFireTimer();
    }



    private void snipe(Entity targetEnemy, TowerComponent towerComp) {
        if (targetEnemy == null) return;

        HealthComponent enemyHealth = targetEnemy.getComponent(HealthComponent.class);
        EnemyComponent enemyComp = targetEnemy.getComponent(EnemyComponent.class);
        if (enemyHealth == null || enemyComp == null) return;

        TowerStats stats = towerComp.stats;

        // Deal damage to main target
        enemyHealth.takeDamage(stats.damage);
        enemyComp.hitFlashTimer = 0.2f;

        if (enemyHealth.isDead) {
            EnemyUtil.killEnemy(targetEnemy, getEngine(), enemyFactory);
        }

        // Start ricochet chain
        performRicochet(targetEnemy, towerComp);

        towerComp.resetFireTimer();
    }

    private void performRicochet(Entity startEnemy, TowerComponent towerComp) {
        TowerStats stats = towerComp.stats;
        int ricochetsLeft = stats.ricochet;
        if (ricochetsLeft <= 0) return;

        Set<Entity> alreadyHit = new HashSet<>();
        alreadyHit.add(startEnemy);

        Entity currentEnemy = startEnemy;

        while (ricochetsLeft > 0) {
            Entity nextEnemy = findClosestEnemy(currentEnemy, alreadyHit);
            if (nextEnemy == null) break;

            HealthComponent nextHealth = nextEnemy.getComponent(HealthComponent.class);
            if (nextHealth != null && !nextHealth.isDead) {
                nextHealth.takeDamage(stats.damage);
                EnemyComponent enemyComp = nextEnemy.getComponent(EnemyComponent.class);
                if (enemyComp != null) {
                    enemyComp.hitFlashTimer = 0.2f;
                }

                if (nextHealth.isDead) {
                    EnemyUtil.killEnemy(nextEnemy, getEngine(), enemyFactory);
                }
            }

            alreadyHit.add(nextEnemy);
            currentEnemy = nextEnemy;
            ricochetsLeft--;
        }
    }

    private Entity findClosestEnemy(Entity fromEnemy, Set<Entity> excludedEnemies) {
        PositionComponent fromPos = fromEnemy.getComponent(PositionComponent.class);
        SpriteComponent fromSprite = fromEnemy.getComponent(SpriteComponent.class);
        if (fromPos == null || fromSprite == null) return null;

        Vector2 fromCenter = calculateCenter(fromPos, fromSprite);
        float ricochetRadius = 150f;

        ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(
            Family.all(PositionComponent.class, SpriteComponent.class, HealthComponent.class,
                EnemyComponent.class, HitboxComponent.class).get()
        );

        Entity closest = null;
        float closestDist = Float.MAX_VALUE;

        for (Entity enemy : enemies) {
            if (excludedEnemies.contains(enemy)) continue;

            PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
            SpriteComponent enemySprite = enemy.getComponent(SpriteComponent.class);
            HealthComponent enemyHealth = enemy.getComponent(HealthComponent.class);
            HitboxComponent enemyHitbox = enemy.getComponent(HitboxComponent.class);

            if (enemyPos == null || enemySprite == null || enemyHealth == null || enemyHitbox == null) continue;
            if (enemyHealth.isDead) continue; // Only alive enemies

            Vector2 enemyCenter = calculateCenter(enemyPos, enemySprite);
            float distance = fromCenter.dst(enemyCenter);

            if (distance <= ricochetRadius + enemyHitbox.radius && distance < closestDist) {
                closest = enemy;
                closestDist = distance;
            }
        }

        return closest;
    }




    private void thump(Entity tower, float range, int explosionDamage) {
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        SpriteComponent TspriteComp = tower.getComponent(SpriteComponent.class);

        TowerStats stats = tower.getComponent(TowerComponent.class).stats;

        // Adjust explosion position for collision detection
        Vector2 explosionCenter = towerPos.position.cpy().add(TspriteComp.sprite.getWidth() / 2f, TspriteComp.sprite.getHeight() / 2f);

        // Create explosion effect (visual representation)
        Entity explosion = new Entity();
        explosion.add(new ExplosionEffectComponent(explosionCenter, range));
        getEngine().addEntity(explosion);

        // Process enemies
        ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(Family.all(PositionComponent.class, EnemyComponent.class).get());
        for (Entity enemy : enemies) {
            PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
            SpriteComponent EspriteComp = enemy.getComponent(SpriteComponent.class);
            HealthComponent enemyHealth = enemy.getComponent(HealthComponent.class);
            HitboxComponent hitbox = enemy.getComponent(HitboxComponent.class);
            EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);

            Vector2 enemyCenter = calculateCenter(enemyPos,EspriteComp);

            if (enemyCenter != null && enemyHealth != null) {
                // Check for explosion impact (collision detection)
                float distance = explosionCenter.dst(enemyCenter);
                boolean isArmored = enemyComp.type.tags.contains(EnemyTag.ARMORED);
                boolean isFlying = enemyComp.type.tags.contains(EnemyTag.FLYING);
                if (distance <= range + hitbox.radius) {
                	if (isArmored && !stats.canShootTank || isFlying && !stats.canShootAir){
                        uiManager.showFloatingText("Blocked!",enemyPos.position.cpy().add(new Vector2(-70,20)),Color.ORANGE);
                        continue;
                    }
                    enemyHealth.takeDamage(explosionDamage);
                    enemyComp.hitFlashTimer = 0.2f;
                    if (enemyHealth.isDead) {
                        EnemyUtil.killEnemy(enemy, getEngine(), enemyFactory);
                    }
                }
            }
        }

        towerComp.resetFireTimer();
    }

    public void setUIManager(UIManager uiManager){
        this.uiManager = uiManager;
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
