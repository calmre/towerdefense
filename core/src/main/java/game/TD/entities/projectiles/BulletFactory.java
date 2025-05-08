package game.TD.entities.projectiles;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool;
import game.TD.components.*;
import game.TD.entities.towers.TowerStats;

public class BulletFactory {

    private static final Texture BULLET_TEXTURE = new Texture("towers/tower_bullet.png");

    private final Pool<Entity> bulletPool;
    private Engine engine;
    public BulletFactory(Engine engine) {
        bulletPool = new Pool<Entity>() {
            @Override
            protected Entity newObject() {
                return createNewBullet();
            }
        };
        this.engine = engine;
    }

    private Entity createNewBullet() {
        Gdx.app.log("EntityAddDebug", "Trying to add entity: bullet");


        Entity bullet = new Entity();

        // One-time setup — these components are always present.
        bullet.add(new VelocityComponent());
        bullet.add(new DirectionComponent());
        bullet.add(new BulletComponent());
        Sprite sprite = new Sprite(BULLET_TEXTURE);
        sprite.setSize(24, 24);
        sprite.setOriginCenter();
        bullet.add(new SpriteComponent(sprite));
        bullet.add(new PositionComponent());


        return bullet;
    }

    public Entity obtainBullet(float x, float y, float speed, Vector2 direction, TowerStats stats, int shotID) {



        Entity bullet = bulletPool.obtain();
        bullet.getComponent(BulletComponent.class).lastEnemyHit = null;
        resetBullet(bullet, x, y, speed, direction, stats, shotID);


        if (engine.getEntities().contains(bullet, true)) {
            Gdx.app.error("BulletFactory", "Trying to add a bullet already registered in the engine!");
            throw new IllegalStateException("Duplicate bullet entity add!");
        }

        return bullet;
    }

    public void freeBullet(Entity bullet) {
        // Only free if the bullet is FULLY removed from engine
        if (engine.getEntities().contains(bullet, true)) {
            Gdx.app.error("BulletFactory", "Trying to free bullet still in engine! Delaying free.");
            return; // Abort freeing — let CleanupSystem or next frame handle it.
        }

        bullet.getComponent(BulletComponent.class).lastEnemyHit = null;
        bulletPool.free(bullet);
    }


    private void resetBullet(Entity bullet, float x, float y, float speed, Vector2 direction, TowerStats stats, int shotID) {

        VelocityComponent vel = bullet.getComponent(VelocityComponent.class);
        vel.speed = speed;
        vel.originalSpeed = speed; // IMPORTANT

        bullet.getComponent(DirectionComponent.class).direction.set(direction);

        BulletComponent bulletComp = bullet.getComponent(BulletComponent.class);
        bulletComp.startPosition.set(x, y);
        bulletComp.maxRange = stats.range * 1.15f;
        bulletComp.damage = stats.getDamage();
        bulletComp.health = stats.getBulletHp();
        bulletComp.shotID = shotID;

        bulletComp.slowMultiplier = stats.slowMult;
        bulletComp.slowDuration = stats.duration;
        bulletComp.poisonDamage = stats.poisonDmg;
        bulletComp.poisonInterval = stats.interval;
        bulletComp.bombDamage = stats.bombDamage;
        bulletComp.bombRadius = stats.bombRadius;
        bulletComp.spreadRadius = stats.spreadRadius;
        bulletComp.ricochetCount = stats.ricochet;

        bulletComp.lastEnemyHit = null; // reset to prevent duplicate hit blocking

        // CRITICAL: Make sure to set the tower that fired this bullet!
        bulletComp.towerEntity = stats.ownerTowerEntity; // ← assuming you track this when shooting!

        SpriteComponent spriteComp = bullet.getComponent(SpriteComponent.class);
        spriteComp.sprite.setRotation(direction.angleDeg() - 90);

        PositionComponent posComp = bullet.getComponent(PositionComponent.class);
        posComp.position.set(x, y);
    }

}
