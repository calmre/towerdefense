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

        if (hp.health <= 0) {
            hp.isDead = true;
        }

        if (!hp.isDead) return;
        if (hp.markedForRemoval) return;

        hp.markedForRemoval = true;  // Only mark for removal
        ec.hitFlashTimer = 0;

        // Reward player now (this part is fine to do immediately)
        PlayerSystem playerSystem = engine.getSystem(PlayerSystem.class);
        if (playerSystem != null) {
            playerSystem.onEnemyDeath(new EnemyDeathEvent(ec.type, ec.type.gold));

        }

        Gdx.app.log("EnemyUtil", "Enemy marked for removal: " + enemy);
    }

}
