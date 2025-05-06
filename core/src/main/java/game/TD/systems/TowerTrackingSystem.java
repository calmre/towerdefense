package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.enemies.EnemyTag;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerUpgradeTable;
import game.TD.targeting.TargetingStrategy;
import game.TD.targeting.TargetingMode;
import game.TD.targeting.TargetingStrategyFactory;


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
        ImmutableArray<Entity> drones = getTowers();

        if (enemies.size() == 0 || towers.size() == 0) return;

        for (Entity tower : towers) {
            updateTowerTarget(tower, enemies);
        }
        for(Entity drone : drones){
            updateTowerTarget(drone, enemies);
        }
    }

    private ImmutableArray<Entity> getEnemies() {
        return engine.getEntitiesFor(Family.all(PositionComponent.class, EnemyComponent.class, SpriteComponent.class).get());
    }

    private ImmutableArray<Entity> getTowers() {
        return engine.getEntitiesFor(Family.all(PositionComponent.class, TowerComponent.class, SpriteComponent.class).get());
    }

    private ImmutableArray<Entity> getDrones() {
        return engine.getEntitiesFor(Family.all(DroneComponent.class).get());
    }


    public void updateTowerTarget(Entity entity, ImmutableArray<Entity> enemies) {
        PositionComponent towerPos = entity.getComponent(PositionComponent.class);
        TowerComponent towerComp = entity.getComponent(TowerComponent.class);
        ParentTowerComponent parentComp = entity.getComponent(ParentTowerComponent.class);

        if (parentComp != null) {
            Entity parentTower = parentComp.parentTower;
            if (parentTower != null) {
                towerComp = parentTower.getComponent(TowerComponent.class);
            }
        }

        SpriteComponent spriteComp = entity.getComponent(SpriteComponent.class);
        TowerStats stats = towerComp.stats;
        if (towerPos == null || towerComp == null) {
            return;
        }

        float height = spriteComp.sprite.getHeight();
        float width = spriteComp.sprite.getWidth();

        TargetingMode mode = towerComp.targetingMode; // from your component
        TargetingStrategy strategy = TargetingStrategyFactory.getStrategy(mode);
        assert strategy != null;

        Entity target = null;
        if(entity.getComponent(DroneComponent.class) != null){
            target = strategy.selectTarget(towerPos.position.cpy().add(width / 2, height / 2), stats.range*0.8f, stats, enemies);
        }else{
            target = strategy.selectTarget(towerPos.position.cpy().add(width / 2, height / 2), stats.range, stats, enemies);
        }

        towerComp.setTargetEnemy(target);

        if (towerComp.previousHighlight != null && towerComp.previousHighlight != target) {
            engine.removeEntity(towerComp.previousHighlight);
            towerComp.previousHighlight = null;
        }

        towerComp.setTargetEnemy(target);

        /*if (target != null) {
            PositionComponent enemyPos = target.getComponent(PositionComponent.class);
            SpriteComponent enemySprite = target.getComponent(SpriteComponent.class);
            WaypointComponent waypointComp = target.getComponent(WaypointComponent.class);


            // Create new highlight only if one doesn't already exist
            if (towerComp.previousHighlight == null) {
                Entity highlight = new Entity();
                highlight.add(new HighlightComponent(enemyPos.position, enemySprite.sprite));
                engine.addEntity(highlight);
                towerComp.previousHighlight = highlight;
            } else {
                // Update existing highlight’s position (optional, if needed)
                HighlightComponent hc = towerComp.previousHighlight.getComponent(HighlightComponent.class);
                if (hc != null) {
                    hc.position = enemyPos.position;
                    hc.sprite = enemySprite.sprite;
                }
            }

            //System.out.println("Tower targeting enemy at: " + enemyPos.position);
        } else {
            //System.out.println("No enemy in range for this tower.");
        }*/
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
