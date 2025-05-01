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

        for (Entity buffSource : towerComp.buffSources) {
            TowerStats buffStats = tm.get(buffSource).stats;

            // Apply range buff (if rangeUp is given)
            if (buffStats.rangeUp != 0) {
                currentStats.range += currentStats.range * buffStats.rangeUp;
            }

            // Apply damage buff (if dmgUp is given)
            if (buffStats.dmgUp != 0) {
                if (towerComp.type == TowerType.BOMBER || towerComp.type == TowerType.AOE) {
                    currentStats.bombDamage += buffStats.dmgUp;
                } else if (towerComp.type != TowerType.SLOW) {
                    currentStats.damage += buffStats.dmgUp;
                }
            }

            // Apply fire rate buff (if frMult is given)
            if (buffStats.frMult != 0) {
                currentStats.fireRate -= currentStats.fireRate * buffStats.frMult;
            }

            // Apply boolean flags (only enable, never disable)
            currentStats.canShootAir = currentStats.canShootAir || buffStats.canShootAir;
            currentStats.canShootTank = currentStats.canShootTank || buffStats.canShootTank;
        }

        // Preserve non-buff fields (e.g., timeInterval, poisonDmg, etc.)
        currentStats.interval = towerComp.originalStats.interval;
        currentStats.poisonDmg = towerComp.originalStats.poisonDmg;
        currentStats.slowMult = towerComp.originalStats.slowMult;
        // ... (any other fields that shouldn't be modified by buffs)

        towerComp.stats = currentStats;
        towerComp.isBuffed = true;
    }
}

