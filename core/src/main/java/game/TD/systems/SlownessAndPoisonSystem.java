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
import game.TD.utils.EnemyUtil;

public class SlownessAndPoisonSystem extends EntitySystem {
    private ImmutableArray<Entity> entities;
    private EnemyFactory enemyFactory;


    public void setEnemyFactory(EnemyFactory enemyFactory){
        this.enemyFactory = enemyFactory;
    }

    @Override
    public void addedToEngine(Engine engine) {
        entities = engine.getEntitiesFor(Family.all(VelocityComponent.class)
            .one(SlownessComponent.class, PoisonComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {

        // Freshly query matching entities every frame:
        ImmutableArray<Entity> currentEntities = getEngine().getEntitiesFor(
            Family.all(VelocityComponent.class)
                .one(SlownessComponent.class, PoisonComponent.class)
                .get());

        Gdx.app.log("SlownessSystem", "Processing " + currentEntities.size() + " entities.");

        for (Entity e : currentEntities) {

            SlownessComponent slow = e.getComponent(SlownessComponent.class);
            PoisonComponent poison = e.getComponent(PoisonComponent.class);
            VelocityComponent vel = e.getComponent(VelocityComponent.class);
            EnemyComponent ec = e.getComponent(EnemyComponent.class);

            float originalSpeed = vel.originalSpeed;

            // ---------- SLOW -----------
            if (slow != null) {
                vel.speed = originalSpeed * slow.slowMultiplier;
                slow.timer += deltaTime;

                if (slow.timer >= slow.duration) {
                    vel.speed = originalSpeed;
                    e.remove(SlownessComponent.class);
                }
            }

            // ---------- POISON -----------
            if (poison != null) {
                poison.timer += deltaTime;

                if (poison.timer >= poison.interval) {
                    HealthComponent hp = e.getComponent(HealthComponent.class);
                    hp.takeDamage(poison.dot);
                    ec.hitFlashTimer = 0.2f;
                    poison.resetTimer();
                }
            }

        }
    }

}
