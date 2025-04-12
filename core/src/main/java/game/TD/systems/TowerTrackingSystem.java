package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;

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
        return engine.getEntitiesFor(Family.all(PositionComponent.class, EnemyComponent.class).get());
    }

    private ImmutableArray<Entity> getTowers() {
        return engine.getEntitiesFor(Family.all(PositionComponent.class, TowerComponent.class).get());
    }

    public void updateTowerTarget(Entity tower, ImmutableArray<Entity> enemies) {
        PositionComponent towerPos = tower.getComponent(PositionComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        SpriteComponent spriteComp = tower.getComponent(SpriteComponent.class);

        if (towerPos == null || towerComp == null) {
            return;
        }

        float height = spriteComp.sprite.getHeight();
        float width = spriteComp.sprite.getWidth();

        Vector2 towerCenter = new Vector2(towerPos.position.cpy().add(width/2,height/2));


        Entity closestEnemy = findClosestEnemy(towerCenter, enemies, towerComp.range);
        towerComp.setTargetEnemy(closestEnemy);

        /*if (closestEnemy != null) {
            System.out.println("Tower targeting enemy at: " + closestEnemy.getComponent(PositionComponent.class).position);
        } else {
            System.out.println("No enemy in range for this tower.");
        }*/
    }

    private Entity findClosestEnemy(Vector2 towerPos, ImmutableArray<Entity> enemies, float range) {
        Entity closestEnemy = null;
        float closestDistance = Float.MAX_VALUE;

        for (Entity enemy : enemies) {
            PositionComponent enemyPos = enemy.getComponent(PositionComponent.class);
            SpriteComponent spriteComp = enemy.getComponent(SpriteComponent.class);

            float height = spriteComp.sprite.getHeight();
            float width = spriteComp.sprite.getWidth();

            Vector2 enemyCenter = new Vector2(enemyPos.position.cpy().add(width/2,height/2));

            if (enemyPos == null) continue;

            float distance = towerPos.dst(enemyCenter);
            if (distance <= range && distance < closestDistance) {
                closestEnemy = enemy;
                closestDistance = distance;
            }
        }
        return closestEnemy;
    }
}
