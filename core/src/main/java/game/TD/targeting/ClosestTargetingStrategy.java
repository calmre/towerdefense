package game.TD.targeting;


import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.EnemyComponent;
import game.TD.components.HitboxComponent;
import game.TD.components.PositionComponent;
import game.TD.components.SpriteComponent;
import game.TD.entities.enemies.EnemyTag;
import game.TD.entities.towers.TowerStats;

public class ClosestTargetingStrategy implements TargetingStrategy {

    @Override
    public Entity selectTarget(Vector2 towerCenter, float range, TowerStats stats, ImmutableArray<Entity> enemies) {
        Entity closestEnemy = null;
        float closestDistance = Float.MAX_VALUE;

        for (Entity enemy : enemies) {
            PositionComponent pos = enemy.getComponent(PositionComponent.class);
            SpriteComponent sprite = enemy.getComponent(SpriteComponent.class);
            HitboxComponent hitbox = enemy.getComponent(HitboxComponent.class);
            if (pos == null || sprite == null || hitbox == null) continue;

            Vector2 enemyCenter = pos.position.cpy().add(sprite.sprite.getWidth() / 2f, sprite.sprite.getHeight() / 2f);
            Vector2 adjusted = enemyCenter.cpy().add(towerCenter.cpy().sub(enemyCenter).nor().scl(hitbox.radius));
            float dist = towerCenter.dst(adjusted);

            if (dist <= range && dist < closestDistance) {
                if (isFlying(enemy) && !stats.canShootAir) continue;
                closestEnemy = enemy;
                closestDistance = dist;
            }
        }
        return closestEnemy;
    }

    private boolean isFlying(Entity enemy) {
        EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);
        return enemyComp.type.tags.contains(EnemyTag.FLYING);
    }

}

