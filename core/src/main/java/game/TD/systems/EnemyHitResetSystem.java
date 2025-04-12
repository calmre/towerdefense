package game.TD.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import game.TD.components.EnemyComponent;

public class EnemyHitResetSystem extends EntitySystem {
    private ImmutableArray<Entity> enemies;

    @Override
    public void addedToEngine(Engine engine) {
        enemies = engine.getEntitiesFor(Family.all(EnemyComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        for (Entity enemy : enemies) {
            EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);
            if (enemyComp != null) {
                enemyComp.resetHits();  // clear bullet hit memory each frame
            }
        }
    }
}

