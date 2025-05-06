package game.TD.utils;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import game.TD.components.*;
import game.TD.entities.enemies.EnemyFactory;
import game.TD.event.EnemyDeathEvent;
import game.TD.systems.PlayerSystem;

public class EnemyUtil {

    public static void killEnemy(Entity enemy, Engine engine, EnemyFactory enemyFactory) {
        if (enemy == null) return;

        HealthComponent hp = enemy.getComponent(HealthComponent.class);
        EnemyComponent ec = enemy.getComponent(EnemyComponent.class);

        if (hp == null || ec == null) return;

        // Sync health & death state
        if (hp.health <= 0) {
            hp.isDead = true;
        }

        // Already dead or removed
        if (!hp.isDead) return;
        if (hp.markedForRemoval) return;

        hp.markedForRemoval = true;

        // Check still present in engine
        if (!engine.getEntities().contains(enemy, true)) return;

        // Give gold/reward
        PlayerSystem playerSystem = engine.getSystem(PlayerSystem.class);
        if (playerSystem != null) {
            playerSystem.onEnemyDeath(new EnemyDeathEvent(ec.type, ec.type.gold));
        }

        // Actually remove & free
        engine.removeEntity(enemy);
        enemyFactory.freeEnemy(enemy);

        ec.hitFlashTimer = 0;

        Gdx.app.log("EnemyUtil", "Enemy killed & removed properly: " + enemy);
    }
}
