package game.TD.targeting;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.enemies.EnemyTag;
import game.TD.entities.towers.TowerStats;

public class LastInLineTargetingStrategy implements TargetingStrategy {

    @Override
    public Entity selectTarget(Vector2 towerCenter, float range, TowerStats stats, ImmutableArray<Entity> enemies) {
        Entity selected = null;
        int lowestIndex = Integer.MAX_VALUE;
        float longestDistToNext = -1f;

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

                if (index < lowestIndex) {
                    if (stats.canShootAir || !isFlying(enemy)) {
                        selected = enemy;
                        lowestIndex = index;
                        longestDistToNext = waypointComp.getDistanceToNext(enemyCenter);
                    }
                } else if (index == lowestIndex) {
                    // tie-breaker: farther from the next waypoint
                    float distToNext = waypointComp.getDistanceToNext(enemyCenter);
                    if (distToNext > longestDistToNext) {
                        if (stats.canShootAir || !isFlying(enemy)) {
                            selected = enemy;
                            longestDistToNext = distToNext;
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
