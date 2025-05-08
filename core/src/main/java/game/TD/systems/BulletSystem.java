package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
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

import static game.TD.entities.towers.TowerType.BASIC;

public class BulletSystem extends EntitySystem {
    private ImmutableArray<Entity> bullets;
    private ImmutableArray<Entity> enemies;
    private ImmutableArray<Entity> towers,drones;
    private UIManager uiManager;
    private BulletFactory bulletFactory;
    private EnemyFactory enemyFactory;
    private Camera camera;

    @Override
    public void addedToEngine(Engine engine) {
        bullets = engine.getEntitiesFor(Family.all(BulletComponent.class, PositionComponent.class, VelocityComponent.class).get());
        enemies = engine.getEntitiesFor(Family.all(EnemyComponent.class, PositionComponent.class).get());
        towers = engine.getEntitiesFor(Family.all(TowerComponent.class).get());
        drones = engine.getEntitiesFor(Family.all(DroneComponent.class).get());
    }
    public void setUiManager(UIManager uiManager){
        this.uiManager = uiManager;
    }
    public void setBulletFactory(BulletFactory bulletFactory) {this.bulletFactory = bulletFactory;}
    public void setEnemyFactory(EnemyFactory enemyFactory) {this.enemyFactory = enemyFactory;}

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
            for (Entity tower : towers){
                TowerComponent towerComp = tower.getComponent(TowerComponent.class);
                TowerStats stats = towerComp.stats;
                for (Entity enemy : enemies) {
                    EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);
                    boolean isFlying = enemyComp.type.tags.contains(EnemyTag.FLYING);
                    if (checkCollision(bullet, enemy)){
                        if (isFlying && !stats.canShootAir) continue;
                        handleBulletCollision(bullet, enemy,deltaTime);
                        break;
                    }
                }
            }
            for (Entity drone : drones){
                ParentTowerComponent parent = drone.getComponent(ParentTowerComponent.class);
                TowerComponent towerComp = parent.parentTower.getComponent(TowerComponent.class);
                TowerStats stats = TowerUpgradeTable.getStats(towerComp.type,towerComp.level);
                for (Entity enemy : enemies) {
                    EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);
                    boolean isFlying = enemyComp.type.tags.contains(EnemyTag.FLYING);
                    if (checkCollision(bullet, enemy)){
                        if (isFlying && !stats.canShootAir) continue; // Skip if tower can't shoot air units
                        handleBulletCollision(bullet, enemy,deltaTime);
                        break;
                    }
                }
            }

            // Remove bullet if out of range
            if (isOutOfRange(bulletPos.position, bulletComp)) {
                engine.removeEntity(bullet);
                bulletFactory.freeBullet(bullet);

            }
        }
    }

    private void handleBulletCollision(Entity bullet, Entity target, float deltaTime) {
        BulletComponent bulletComponent = bullet.getComponent(BulletComponent.class);
        EnemyComponent enemyComponent = target.getComponent(EnemyComponent.class);
        HealthComponent enemyHp = target.getComponent(HealthComponent.class);
        PositionComponent enemyPosition = target.getComponent(PositionComponent.class);
        SpriteComponent spriteComp = target.getComponent(SpriteComponent.class);
        if (enemyHp.isDead) return;

        Entity tower = bulletComponent.towerEntity;
        if (tower == null) return; // Fallback

        boolean isDrone = tower.getComponent(DroneComponent.class) != null;
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);

        if (isDrone) {
            ParentTowerComponent parent = tower.getComponent(ParentTowerComponent.class);
            towerComp = parent.parentTower.getComponent(TowerComponent.class);
        }

        if (towerComp == null) return;

        TowerStats stats = towerComp.stats;

        if (bulletComponent == null || enemyComponent == null || enemyHp == null) return;

        // --------------- PENETRATION CHECK -------------------

        if (bulletComponent.lastEnemyHit == target) {
            return;
        }

        bulletComponent.lastEnemyHit = target;

        // --------------- DAMAGE APPLICATION ------------------

        boolean isArmored = enemyComponent.type.tags.contains(EnemyTag.ARMORED);
        Vector3 worldPos = new Vector3(enemyPosition.position.x+spriteComp.sprite.getWidth()/2 ,
            enemyPosition.position.y+spriteComp.sprite.getHeight()/2, 0);
        Vector3 screenPos = camera.project(worldPos);

        if (isArmored && !stats.canShootTank && towerComp.type != TowerType.SLOW) {
            uiManager.showFloatingText("Blocked!", new Vector2(screenPos.x, screenPos.y), Color.ORANGE);
            bulletComponent.damage = 0;
        }

        Gdx.app.log("CollisionCheck","bullet shot by "+towerComp.type+" and hit an enemy!");

        switch (towerComp.type) {
            case BASIC:
                enemyHp.takeDamage(bulletComponent.damage);
                if(!isArmored){
                    enemyComponent.hitFlashTimer = 0.2f;
                }
                break;
            case BOMBER:
                triggerExplosion(bullet, bulletComponent.bombRadius, bulletComponent.bombDamage, stats);
                break;
            case SLOW:
                triggerEffect(bullet, bulletComponent.slowMultiplier, bulletComponent.spreadRadius,
                    bulletComponent.slowDuration, bulletComponent.poisonInterval,
                    bulletComponent.poisonDamage, stats);
                break;
            default:
                enemyHp.takeDamage(bulletComponent.damage);
                if(!isArmored){
                    enemyComponent.hitFlashTimer = 0.2f;
                }
                break;
        }

        // --------------- KILL CHECK ------------------
        EnemyUtil.killEnemy(target, getEngine(), enemyFactory);

        // --------------- PENETRATION REDUCTION ------------------

        bulletComponent.health--;

        if (bulletComponent.health <= 0) {
            getEngine().removeEntity(bullet); // Bullet destroyed
            bulletFactory.freeBullet(bullet);
        }
    }



    private boolean checkCollision(Entity bullet, Entity enemy) {
        PositionComponent bulletPos = bullet.getComponent(PositionComponent.class);
        SpriteComponent BspriteComp = bullet.getComponent(SpriteComponent.class);
        PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
        SpriteComponent EspriteComp = enemy.getComponent(SpriteComponent.class);
        HitboxComponent hitbox = enemy.getComponent(HitboxComponent.class);
        Vector2 bulletCenter = new Vector2(bulletPos.position.cpy().add(BspriteComp.sprite.getWidth()/2f,BspriteComp.sprite.getHeight()/2f));
        Vector2 enemyCenter = new Vector2(enemyPos.position.cpy().add(EspriteComp.sprite.getWidth()/2f,EspriteComp.sprite.getHeight()/2f));
        if (bulletCenter == null || enemyCenter == null) return false;

        float collisionRadius = 16f; // Adjust based on enemy/bullet size
        return bulletCenter.dst(enemyCenter) <= collisionRadius + hitbox.radius;

    }

    private boolean isOutOfRange(Vector2 currentPos, BulletComponent bulletComp) {
        return currentPos.dst(bulletComp.startPosition) > bulletComp.maxRange;
    }

    private void triggerExplosion(Entity bomberBullet,float explosionRadius, int explosionDamage, TowerStats stats) {
        PositionComponent bulletPos = bomberBullet.getComponent(PositionComponent.class);
        SpriteComponent bulletSprite = bomberBullet.getComponent(SpriteComponent.class);
        float Hheight = bulletSprite.sprite.getHeight()/2;
        float Hwidth = bulletSprite.sprite.getWidth()/2;

        Vector2 explosionCenter = new Vector2(bulletPos.position.cpy().add(Hheight,Hwidth));

        // Get all enemy entities
        ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(Family.all(PositionComponent.class, EnemyComponent.class).get());
        for (Entity enemy : enemies) {
            PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
            EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);

            SpriteComponent spriteComp = enemy.getComponent(SpriteComponent.class);
            HealthComponent enemyHealth = enemy.getComponent(HealthComponent.class);
            HitboxComponent hitbox = enemy.getComponent(HitboxComponent.class);

            if (enemyHealth.isDead) continue;  // skip already dead enemies


            boolean isFlying = enemyComp.type.tags.contains(EnemyTag.FLYING);

            Vector2 enemyCenter = enemyPos.position.cpy().add(spriteComp.sprite.getWidth()/2f,spriteComp.sprite.getHeight()/2f);
            if (enemyCenter != null && enemyHealth != null) {
                if (explosionCenter.dst(enemyCenter) <= explosionRadius+ hitbox.radius) {
                    if (isFlying && !stats.canShootAir) {
                        continue; // Skip if tower can't shoot air units
                    }
                    enemyHealth.takeDamage(explosionDamage);
                    enemyComp.hitFlashTimer = 0.2f;
                    if (enemyHealth.isDead) {
                        EnemyUtil.killEnemy(enemy, getEngine(), enemyFactory);
                    }

                }
            }
        }
        // Remove the bomber bullet after explosion
        getEngine().removeEntity(bomberBullet);
        bulletFactory.freeBullet(bomberBullet);
        Entity explosion = new Entity();
        explosion.add(new ExplosionEffectComponent(explosionCenter, explosionRadius));
        getEngine().addEntity(explosion);
    }


    private void triggerEffect(Entity frostBullet,float slowMult,float explosionRadius,float duration,float interval, int poisonDmg, TowerStats stats){
        PositionComponent bulletPos = frostBullet.getComponent(PositionComponent.class);
        SpriteComponent bulletSprite = frostBullet.getComponent(SpriteComponent.class);
        float Hheight = bulletSprite.sprite.getHeight()/2;
        float Hwidth = bulletSprite.sprite.getWidth()/2;

        Vector2 explosionCenter = new Vector2(bulletPos.position.cpy().add(Hheight,Hwidth));

        ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(Family.all(PositionComponent.class, EnemyComponent.class).get());
        for (Entity enemy : enemies) {
            PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
            SpriteComponent spriteComp = enemy.getComponent(SpriteComponent.class);
            HealthComponent enemyHealth = enemy.getComponent(HealthComponent.class);
            HitboxComponent hitbox = enemy.getComponent(HitboxComponent.class);
            EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);

            Vector2 enemyCenter = enemyPos.position.cpy().add(spriteComp.sprite.getWidth()/2f,spriteComp.sprite.getHeight()/2f);
            boolean isFlying = enemyComp.type.tags.contains(EnemyTag.FLYING);
            if (enemyCenter != null && enemyHealth != null) {
                if (explosionCenter.dst(enemyCenter) <= explosionRadius+ hitbox.radius) {
                    if (isFlying && !stats.canShootAir) {
                        continue; // Skip if tower can't shoot air units
                    }
                    applySlowAndPoison(enemy,slowMult,duration,poisonDmg,interval);
                }
            }
        }

        getEngine().removeEntity(frostBullet);
        bulletFactory.freeBullet(frostBullet);

        Entity explosion = new Entity();
        explosion.add(new ExplosionEffectComponent(explosionCenter, explosionRadius));
        getEngine().addEntity(explosion);
    }

    private void applySlowAndPoison(Entity enemy, float slowMul, float duration, int dotDmg, float dotInterval) {
        SlownessComponent slow = enemy.getComponent(SlownessComponent.class);
        PoisonComponent poison = enemy.getComponent(PoisonComponent.class);

        Gdx.app.log("ApplySlow", "Applying slow to enemy: " + enemy);

        // Handle SLOW
        if (slow == null) {
            slow = new SlownessComponent(slowMul, duration);
            enemy.add(slow);
        } else {
            // Only update slow if stronger
            if (slowMul < slow.slowMultiplier) {
                slow.slowMultiplier = slowMul;
                slow.timer = 0; // reset if stronger slow
            }
            if (duration > slow.duration) {
                slow.duration = duration;
            }
        }

        // Handle POISON
        if (dotDmg > 0 && dotInterval > 0) {
            if (poison == null) {
                poison = new PoisonComponent(dotDmg, duration, dotInterval);
                enemy.add(poison);
            } else {
                boolean strongerPoison = dotDmg > poison.dot;
                boolean fasterTick = dotInterval < poison.interval;

                if (strongerPoison || fasterTick) {
                    poison.dot = dotDmg;
                    poison.interval = dotInterval;
                    poison.timer = 0; // reset timer ONLY if stronger poison
                }
                poison.duration = Math.max(poison.duration, duration);
            }
        } else {
            if (poison != null) {
                enemy.remove(PoisonComponent.class);
            }
        }
    }


    public void setCamera(Camera camera){
        this.camera = camera;
    }



}








