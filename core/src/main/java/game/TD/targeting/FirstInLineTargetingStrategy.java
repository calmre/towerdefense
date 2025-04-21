package game.TD.targeting;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.enemies.EnemyTag;
import game.TD.entities.towers.TowerStats;

public class FirstInLineTargetingStrategy implements TargetingStrategy {

    @Override
    public Entity selectTarget(Vector2 towerCenter, float range, TowerStats stats, ImmutableArray<Entity> enemies) {
        Entity selected = null;
        int highestIndex = -1;
        float shortestDistToNext = Float.MAX_VALUE;

        for (Entity enemy : enemies) {
            PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
            HitboxComponent hitbox = enemy.getComponent(HitboxComponent.class);
            WaypointComponent waypointComp = enemy.getComponent(WaypointComponent.class);
            SpriteComponent spriteComp = enemy.getComponent(SpriteComponent.class);

            if (enemyPos == null || hitbox == null || waypointComp == null || spriteComp == null) continue;

            Vector2 enemyCenter = enemyPos.position.cpy().add(spriteComp.sprite.getWidth() / 2, spriteComp.sprite.getHeight() / 2);
            float distanceToTower = towerCenter.dst(enemyCenter);
            float effectiveRange = range + hitbox.radius;

            if (distanceToTower <= effectiveRange) {
                int index = waypointComp.currentIndex;

                if (index > highestIndex) {
                    if (stats.canShootAir || !isFlying(enemy)) {
                        selected = enemy;
                        highestIndex = index;
                        shortestDistToNext = waypointComp.getDistanceToNext(enemyCenter);
                    }
                } else if (index == highestIndex) {
                    // tie-breaker: closer to the next waypoint
                    if (waypointComp.getDistanceToNext(enemyCenter) < shortestDistToNext)
                        if (stats.canShootAir || !isFlying(enemy)) {
                            selected = enemy;
                            shortestDistToNext = waypointComp.getDistanceToNext(enemyCenter);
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
