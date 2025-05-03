package game.TD.systems;
import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Array;
import game.TD.components.*;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;


public class BuffSystem extends EntitySystem {
    private ImmutableArray<Entity> regularTowers,buffTowers;
    private ComponentMapper<TowerComponent> tm;
    private ComponentMapper<PositionComponent> pm;
    private ComponentMapper<BuffComponent> bm;

    @Override
    public void addedToEngine(Engine engine) {
        tm = ComponentMapper.getFor(TowerComponent.class);
        pm = ComponentMapper.getFor(PositionComponent.class);
        bm = ComponentMapper.getFor(BuffComponent.class);
        regularTowers = engine.getEntitiesFor(
            Family.all(TowerComponent.class, PositionComponent.class).get()
        );
        buffTowers = engine.getEntitiesFor(
                Family.all(TowerComponent.class, PositionComponent.class,BuffComponent.class).get()
                );
    }

    @Override
    public void update(float deltaTime) {

        if (buffTowers.size() == 0) return;

        // Second pass: apply buffs
        
        for (Entity regularTower : regularTowers) {
            revertToOriginalStats(tm.get(regularTower));
        }
        
        
        for (Entity regularTower : regularTowers) {
            PositionComponent towerPos = pm.get(regularTower);
            TowerComponent towerComp = tm.get(regularTower);
            
            // Find the highest level buff tower in range
            Entity strongestBuffTower = null;
            int highestLevel = -1;
            
            for (Entity buffTower : buffTowers) {
                PositionComponent buffPos = pm.get(buffTower);
                float distance = buffPos.center.dst(towerPos.center);
                TowerComponent buffTc = tm.get(buffTower);
                
                if (distance <= buffTc.stats.range + 34f && buffTc.level > highestLevel) {
                    strongestBuffTower = buffTower;
                    highestLevel = buffTc.level;
                }
            }
            
            // Apply the strongest buff if found
            if (strongestBuffTower != null) {
                applyBuffs(strongestBuffTower, towerComp);
            }
        }
    }
    

    private void applyBuffs(Entity buffSource, TowerComponent towerComp) {
        if (towerComp.originalStats == null) {
            towerComp.originalStats = TowerUpgradeTable.getStats(towerComp.type, towerComp.level).copy();
        }

        towerComp.buffSources.add(buffSource);
        recalculateBuffedStats(towerComp);
    }

    private void revertToOriginalStats(TowerComponent towerComp) {
        if (towerComp.originalStats != null) {
            towerComp.stats = towerComp.originalStats.copy();
            towerComp.buffSources.clear();
            towerComp.originalStats = null;
            towerComp.isBuffed = false;
        }
    }

    private void recalculateBuffedStats(TowerComponent towerComp) {
        // Start with original stats (unchanged)
        TowerStats currentStats = towerComp.originalStats.copy();
        
        float totalRangeMultiplier = 1f;
        int totalDamageBonus = 0;
        float totalFireRateMultiplier = 1f;


        if(currentStats.interval == 0){
            currentStats.interval = TowerUpgradeTable.getStats(towerComp.type,towerComp.level).interval;
        }
        
        currentStats.canShootAir = TowerUpgradeTable.getStats(towerComp.type,towerComp.level).canShootAir;
        currentStats.canShootTank = TowerUpgradeTable.getStats(towerComp.type,towerComp.level).canShootTank;

        for (Entity buffSource : towerComp.buffSources) {
            TowerStats buffStats = tm.get(buffSource).stats;

            // Accumulate range multipliers
            if (buffStats.rangeUp != 0) {
                totalRangeMultiplier += buffStats.rangeUp;
            }

            // Accumulate damage bonuses
            if (buffStats.dmgUp != 0) {
                totalDamageBonus += buffStats.dmgUp;
            }

            // Accumulate fire rate multipliers
            if (buffStats.frMult != 0) {
                totalFireRateMultiplier *= (1 - buffStats.frMult);
            }
            totalRangeMultiplier = Math.min(totalRangeMultiplier, 2.0f);
            
            // Boolean flags
            currentStats.range = towerComp.originalStats.range * totalRangeMultiplier;

            if (towerComp.type == TowerType.BOMBER || towerComp.type == TowerType.AOE) {
                currentStats.bombDamage = towerComp.originalStats.bombDamage + totalDamageBonus;
            } else if (towerComp.type != TowerType.SLOW) {
                currentStats.damage = towerComp.originalStats.damage + totalDamageBonus;
            }

            currentStats.fireRate = towerComp.originalStats.fireRate * totalFireRateMultiplier;

            // Ensure minimum values
            currentStats.fireRate = Math.max(0.1f, currentStats.fireRate); // Don't let fire rate go to zero
            
            currentStats.canShootAir =  currentStats.canShootAir || buffStats.canShootAir;
            currentStats.canShootTank = currentStats.canShootTank || buffStats.canShootTank;
            
            towerComp.stats = currentStats;
            towerComp.isBuffed = true;
        }
    }
}

