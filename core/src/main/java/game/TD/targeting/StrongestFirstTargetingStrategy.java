package game.TD.targeting;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.enemies.EnemyTag;
import game.TD.entities.towers.TowerStats;

public class StrongestFirstTargetingStrategy implements TargetingStrategy {

    @Override
    public Entity selectTarget(Vector2 towerCenter, float range, TowerStats stats, ImmutableArray<Entity> enemies) {
        Entity selected = null;
        float highestHealth = -1f;
        int highestIndex = -1;
        float shortestDistToNext = Float.MAX_VALUE;

        for (Entity enemy : enemies) {
            PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
            HitboxComponent hitbox = enemy.getComponent(HitboxComponent.class);
            WaypointComponent waypointComp = enemy.getComponent(WaypointComponent.class);
            SpriteComponent spriteComp = enemy.getComponent(SpriteComponent.class);
            HealthComponent healthComp = enemy.getComponent(HealthComponent.class);

            if (enemyPos == null || hitbox == null || waypointComp == null || spriteComp == null || healthComp == null)
                continue;

            Vector2 enemyCenter = enemyPos.position.cpy().add(spriteComp.sprite.getWidth() / 2, spriteComp.sprite.getHeight() / 2);
            float distanceToTower = towerCenter.dst(enemyCenter);
            float effectiveRange = range + hitbox.radius;

            if (distanceToTower <= effectiveRange) {
                float enemyHealth = healthComp.health;

                if (enemyHealth > highestHealth) {
                    if (stats.canShootAir || !isFlying(enemy)) {
                        selected = enemy;
                        highestHealth = enemyHealth;
                        highestIndex = waypointComp.currentIndex;
                        shortestDistToNext = waypointComp.getDistanceToNext(enemyCenter);
                    }
                } else if (enemyHealth == highestHealth) {
                    int index = waypointComp.currentIndex;
                    float distToNext = waypointComp.getDistanceToNext(enemyCenter);

                    if (index > highestIndex || (index == highestIndex && distToNext < shortestDistToNext)) {
                        if (stats.canShootAir || !isFlying(enemy)) {
                            selected = enemy;
                            highestIndex = index;
                            shortestDistToNext = distToNext;
                        }
                    }
                }
            }
        }

        return selected;
    }

    private boolean isFlying(Entity enemy) {
        EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);
        return enemyComp != null && enemyComp.type.tags.contains(EnemyTag.FLYING);
    }
}
