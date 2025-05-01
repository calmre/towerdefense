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
    private ImmutableArray<Entity> towers;
    private ComponentMapper<TowerComponent> tm;
    private ComponentMapper<PositionComponent> pm;

    @Override
    public void addedToEngine(Engine engine) {
        tm = ComponentMapper.getFor(TowerComponent.class);
        pm = ComponentMapper.getFor(PositionComponent.class);
        towers = engine.getEntitiesFor(
            Family.all(TowerComponent.class, PositionComponent.class).get()
        );
    }

    @Override
    public void update(float deltaTime) {
        // Create separate lists
        Array<Entity> buffTowers = new Array<>();
        Array<Entity> regularTowers = new Array<>();
        //Gdx.app.log("towerCount", String.valueOf(towers.size()));

        // First pass: categorize towers
        for (Entity tower : towers) {

            if (tm.get(tower).type == TowerType.BUFF) {
                buffTowers.add(tower);
            } else {
                regularTowers.add(tower);
            }
        }


        if (buffTowers.size == 0) return;

        // Second pass: apply buffs
        for (Entity buffTower : buffTowers) {
            PositionComponent buffPos = pm.get(buffTower);
            TowerComponent buffTc = tm.get(buffTower);

            for (Entity regularTower : regularTowers) {
                // Process buff application
                PositionComponent towerPos = pm.get(regularTower);
                TowerComponent towerComp = tm.get(regularTower);

                revertToOriginalStats(tm.get(regularTower));

                float distance = buffPos.center.dst(towerPos.center);

                if (distance <= buffTc.stats.range + 34f) {
                    TowerComponent towerTc = tm.get(regularTower);
                    if (!towerTc.buffSources.contains(buffTower)) {
                        applyBuffs(buffTower, towerTc);
                    }
                }
            }
        }
    }

    private void applyBuffs(Entity buffSource, TowerComponent towerComp) {
        if (towerComp.originalStats == null) {
            towerComp.originalStats = TowerUpgradeTable.getStats(towerComp.type, towerComp.level).copy();
           // System.out.println(towerComp.originalStats.interval+" "+towerComp.stats.interval);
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
        // Start with fresh copy of original stats
        TowerStats currentStats = towerComp.originalStats.copy();

        for (Entity buffSource : towerComp.buffSources) {
            TowerStats buffStats = tm.get(buffSource).stats;

            // Range (percentage increase)
            if (buffStats.rangeUp != 0) {
                currentStats.range += currentStats.range * buffStats.rangeUp;
            }

            // Damage (flat increase)
            if (buffStats.dmgUp != 0) {
                if (towerComp.type == TowerType.BOMBER || towerComp.type == TowerType.AOE) {
                    currentStats.bombDamage += buffStats.dmgUp;
                } else {
                    currentStats.damage += buffStats.dmgUp;
                }
            }

            // Fire Rate (percentage decrease)
            if (buffStats.frMult != 0) {
                currentStats.fireRate -= currentStats.fireRate * buffStats.frMult;
            }

            // Boolean flags (only enable, never disable)
            currentStats.canShootAir = currentStats.canShootAir || buffStats.canShootAir;
            currentStats.canShootTank = currentStats.canShootTank || buffStats.canShootTank;
        }

        // All other fields (bombRadius, interval, etc.) remain unchanged from originalStats
        towerComp.stats = currentStats;
        towerComp.isBuffed = true;
    }
}

