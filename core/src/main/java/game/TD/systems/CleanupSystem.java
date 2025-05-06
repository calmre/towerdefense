package game.TD.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import game.TD.components.EnemyComponent;
import game.TD.components.HealthComponent;
import game.TD.components.PoisonComponent;
import game.TD.components.SlownessComponent;
import game.TD.entities.enemies.EnemyFactory;

public class CleanupSystem extends EntitySystem {
    private EnemyFactory enemyFactory;

    public CleanupSystem(EnemyFactory factory) {
        this.enemyFactory = factory;
    }

    public void update(float deltaTime) {
        ImmutableArray<Entity> enemies = getEngine().getEntitiesFor(
            Family.all(HealthComponent.class, EnemyComponent.class).get());

        for (Entity enemy : enemies) {
            enemy.remove(SlownessComponent.class);
            enemy.remove(PoisonComponent.class);
            HealthComponent hp = enemy.getComponent(HealthComponent.class);
            if (hp != null && hp.markedForRemoval) {

                // Only remove once
                if (getEngine().getEntities().contains(enemy, true)) {
                    Gdx.app.log("[CleanupSystem]", "Removing enemy: " + enemy);
                    getEngine().removeEntity(enemy);
                }

                enemyFactory.freeEnemy(enemy);

                // 👇 VERY IMPORTANT: clear marker to avoid repeat freeing!
                hp.markedForRemoval = false;
            }
        }
    }

}
