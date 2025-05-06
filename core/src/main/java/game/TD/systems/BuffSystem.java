package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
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

            // ✅ Always start from the latest stats for the current level

            float intervalCheck = TowerUpgradeTable.getStats(towerComp.type, towerComp.level).interval;

            TowerStats baseStats = TowerUpgradeTable.getStats(towerComp.type, towerComp.level).copy();

            // Buff accumulators
            float totalRangeMultiplier = 1f;
            int totalDamageBonus = 0;
            float totalFireRateMultiplier = 1f;
            boolean canShootAir = baseStats.canShootAir;
            boolean canShootTank = baseStats.canShootTank;

            // ✅ Find the highest level buff tower in range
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

            // ✅ Apply buffs if we found one
            if (strongestBuffTower != null) {
                TowerStats buffStats = tm.get(strongestBuffTower).stats;

                // Accumulate buffs
                totalRangeMultiplier += buffStats.rangeUp;
                totalDamageBonus += buffStats.dmgUp;
                totalFireRateMultiplier *= (1 - buffStats.frMult);

                canShootAir |= buffStats.canShootAir;
                canShootTank |= buffStats.canShootTank;
            }

            // ✅ Clamp range multiplier
            totalRangeMultiplier = Math.min(totalRangeMultiplier, 2.0f);

            // ✅ Apply buffs to the base stats
            baseStats.range *= totalRangeMultiplier;

            if (towerComp.type == TowerType.BOMBER || towerComp.type == TowerType.AOE) {
                baseStats.bombDamage += totalDamageBonus;
            } else if (towerComp.type == TowerType.SLOW) {
                baseStats.poisonDmg += totalDamageBonus;
            }else{
                baseStats.damage += totalDamageBonus;
            }

            baseStats.fireRate *= totalFireRateMultiplier;
            baseStats.fireRate = Math.max(0.2f, baseStats.fireRate);

            baseStats.canShootAir = canShootAir;
            baseStats.canShootTank = canShootTank;

            // ✅ Finally, assign the fully buffed stats

           // if (towerComp.type == TowerType.SLOW) {
            //    Gdx.app.log("Buffed Poison Tower Stats",
            //        "poisonDmg=" + baseStats.poisonDmg +
            //            ", interval=" + baseStats.interval);
           // }

            towerComp.stats = baseStats;
            towerComp.isBuffed = strongestBuffTower != null;
        }
    }
}

