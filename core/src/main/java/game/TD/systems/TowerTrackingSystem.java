package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.enemies.EnemyTag;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerUpgradeTable;

public class TowerTrackingSystem extends EntitySystem {

    private Engine engine;

    @Override
    public void addedToEngine(Engine engine) {
        this.engine = engine;
    }

    @Override
    public void update(float deltaTime) {
        if (engine == null) return;

        ImmutableArray<Entity> enemies = getEnemies();
        ImmutableArray<Entity> towers = getTowers();

        if (enemies.size() == 0 || towers.size() == 0) return;

        for (Entity tower : towers) {
            updateTowerTarget(tower, enemies);
        }
    }

    private ImmutableArray<Entity> getEnemies() {
        return engine.getEntitiesFor(Family.all(PositionComponent.class, EnemyComponent.class, SpriteComponent.class).get());
    }

    private ImmutableArray<Entity> getTowers() {
        return engine.getEntitiesFor(Family.all(PositionComponent.class, TowerComponent.class, SpriteComponent.class).get());
    }

    public void updateTowerTarget(Entity tower, ImmutableArray<Entity> enemies) {
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        SpriteComponent spriteComp = tower.getComponent(SpriteComponent.class);
        TowerStats stats = TowerUpgradeTable.getStats(towerComp.type, towerComp.level);
        if (towerPos == null || towerComp == null) {
            return;
        }

        float height = spriteComp.sprite.getHeight();
        float width = spriteComp.sprite.getWidth();


        Entity closestEnemy = findClosestEnemy(towerComp, towerPos.position.cpy().add(height/2,width/2), enemies, stats.range);
        towerComp.setTargetEnemy(closestEnemy);

        if (closestEnemy != null) {
            System.out.println("Tower targeting enemy at: " + closestEnemy.getComponent(PositionComponent.class).position);
        } else {
            System.out.println("No enemy in range for this tower.");
        }
    }

    private Entity findClosestEnemy(TowerComponent towerComp, Vector2 towerPos, ImmutableArray<Entity> enemies, float range) {
        Entity closestEnemy = null;
        float closestDistance = Float.MAX_VALUE;
        TowerStats stats = TowerUpgradeTable.getStats(towerComp.type, towerComp.level);

        for (Entity enemy : enemies) {
            PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
            SpriteComponent spriteComp = enemy.getComponent(SpriteComponent.class);
            HitboxComponent hitbox = enemy.getComponent(HitboxComponent.class);

            float height = spriteComp.sprite.getHeight();
            float width = spriteComp.sprite.getWidth();

            Vector2 enemyCenter = new Vector2(enemyPos.position.cpy().add(width/2,height/2));

            if (enemyPos == null) continue;
            Vector2 dirToTower = towerPos.cpy().sub(enemyCenter).nor();
            Vector2 hitboxOffset = dirToTower.scl(hitbox.radius);
            Vector2 adjustedEnemyPos = enemyCenter.cpy().add(hitboxOffset);
            float distance = towerPos.dst(adjustedEnemyPos);
            if (distance <= range && distance < closestDistance) {
                if (isFlying(enemy)) {
                    if (stats.canShootAir) {
                        closestEnemy = enemy;
                        closestDistance = distance;
                    }
                } else {
                    closestEnemy = enemy;
                    closestDistance = distance;
                }
            }

        }
        return closestEnemy;
    }

    private boolean isFlying(Entity enemy){
        EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);
        return enemyComp.type.tags.contains(EnemyTag.FLYING);
    }
    private boolean isArmored(Entity enemy){
        EnemyComponent enemyComp = enemy.getComponent(EnemyComponent.class);
        return enemyComp.type.tags.contains(EnemyTag.ARMORED);
    }
}
