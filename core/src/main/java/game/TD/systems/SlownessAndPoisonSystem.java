package game.TD.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import game.TD.components.*;
import game.TD.entities.enemies.EnemyFactory;
import game.TD.event.EnemyDeathEvent;

public class SlownessAndPoisonSystem extends EntitySystem {
    private ImmutableArray<Entity> entities;
    private EnemyFactory enemyFactory;


    public void setEnemyFactory(EnemyFactory enemyFactory){
        this.enemyFactory = enemyFactory;
    }

    @Override
    public void addedToEngine(Engine engine) {
        entities = engine.getEntitiesFor(Family.all(SlownessComponent.class, VelocityComponent.class,PoisonComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        for (Entity e : entities) {
            SlownessComponent slow = e.getComponent(SlownessComponent.class);
            PoisonComponent poison = e.getComponent(PoisonComponent.class);
            VelocityComponent vel = e.getComponent(VelocityComponent.class);
            EnemyComponent ec = e.getComponent(EnemyComponent.class);
            // Apply slowed speed
            float originalSpeed = vel.originalSpeed; // You should store this somewhere
            vel.speed = originalSpeed * slow.slowMultiplier;

            slow.timer += deltaTime;
            poison.timer += deltaTime;
            float interval = poison.interval;

            if(interval != 0){
                HealthComponent hp = e.getComponent(HealthComponent.class);
                if(poison.timer >= interval){
                    hp.takeDamage(poison.dot);
                    ec.hitFlashTimer = 0.2f;
                    poison.resetTimer();
                }
                if(hp.health == 0){
                    hp.isDead = true;
                }
                if(hp.isDead){
                    PlayerSystem playerSystem = getEngine().getSystem(PlayerSystem.class);
                    if (playerSystem != null) {
                        playerSystem.onEnemyDeath(new EnemyDeathEvent(ec.type, ec.type.gold));
                    }
                    getEngine().removeEntity(e);
                    enemyFactory.freeEnemy(e);
                }
            }


            if (slow.timer >= slow.duration) {
                vel.speed = originalSpeed;
                e.remove(SlownessComponent.class);
                e.remove(PoisonComponent.class);
            }



        }
    }
}
