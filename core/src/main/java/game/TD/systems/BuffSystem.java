package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import game.TD.components.*;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;

public class BuffSystem extends EntitySystem {

    private ImmutableArray<Entity> regularTowers, buffTowers;
    private ComponentMapper<TowerComponent> tm;
    private ComponentMapper<PositionComponent> pm;

    @Override
    public void addedToEngine(Engine engine) {
        tm = ComponentMapper.getFor(TowerComponent.class);
        pm = ComponentMapper.getFor(PositionComponent.class);

        regularTowers = engine.getEntitiesFor(
            Family.all(TowerComponent.class, PositionComponent.class).get()
        );
        buffTowers = engine.getEntitiesFor(
            Family.all(TowerComponent.class, PositionComponent.class, BuffComponent.class).get()
        );
    }

    @Override
    public void update(float deltaTime) {

        for (Entity regularTower : regularTowers) {
            TowerComponent towerComp = tm.get(regularTower);
            PositionComponent towerPos = pm.get(regularTower);

            // Revert to original stats or capture them the first time
            if (towerComp.originalStats == null) {
                towerComp.originalStats = TowerUpgradeTable.getStats(towerComp.type, towerComp.level).copy();
            }
            TowerStats baseStats = towerComp.originalStats.copy();

            // Buff accumulators
            float totalRangeMultiplier = 1f;
            int totalDamageBonus = 0;
            float totalFireRateMultiplier = 1f;
            boolean canShootAir = baseStats.canShootAir;
            boolean canShootTank = baseStats.canShootTank;

            // Find the highest level buff tower in range (your existing logic)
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

            // Apply buffs if we found a valid buff tower
            if (strongestBuffTower != null) {
                TowerStats buffStats = tm.get(strongestBuffTower).stats;

                // Accumulate buffs
                totalRangeMultiplier += buffStats.rangeUp;
                totalDamageBonus += buffStats.dmgUp;
                totalFireRateMultiplier *= (1 - buffStats.frMult);

                canShootAir |= buffStats.canShootAir;
                canShootTank |= buffStats.canShootTank;
            }

            // Clamp values
            totalRangeMultiplier = Math.min(totalRangeMultiplier, 2.0f);

            // Apply accumulated buffs to stats
            baseStats.range *= totalRangeMultiplier;

            if (towerComp.type == TowerType.BOMBER || towerComp.type == TowerType.AOE) {
                baseStats.bombDamage += totalDamageBonus;
            } else if (towerComp.type != TowerType.SLOW) {
                baseStats.damage += totalDamageBonus;
            }

            baseStats.fireRate *= totalFireRateMultiplier;
            baseStats.fireRate = Math.max(0.2f, baseStats.fireRate);

            baseStats.canShootAir = canShootAir;
            baseStats.canShootTank = canShootTank;

            // Finally, assign the new stats
            towerComp.stats = baseStats;
            towerComp.isBuffed = strongestBuffTower != null;
        }
    }
}
