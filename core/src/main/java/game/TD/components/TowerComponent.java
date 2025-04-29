package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;
import game.TD.targeting.TargetingMode;

import java.util.HashSet;
import java.util.Set;

public class TowerComponent implements Component {
    public TowerType type;
    public float range;
    public TargetingMode targetingMode;
    public int level;
    public float fireTimer;
    public Entity targetEnemy;
    public Entity previousHighlight;
    public TowerStats stats;
    public Set<Entity> buffSources = new HashSet<>();
    public boolean isBuffed = false;
    public TowerStats originalStats = null;

    public TowerComponent(TowerType type,int level,TargetingMode targetingMode) {
        this.type = type;
        this.targetingMode = targetingMode;
        this.level = level;
        this.fireTimer = 0f;
        this.targetEnemy = null;
        this.stats = TowerUpgradeTable.getStats(type,level);
        this.originalStats = stats;

    }


    public Entity getTargetEnemy() {
        return targetEnemy;
    }

    // Setters
    public void setTargetEnemy(Entity targetEnemy) {
        this.targetEnemy = targetEnemy;
    }

    public void updateFireTimer(float deltaTime) {
        fireTimer += deltaTime;
    }

    public boolean canFire(float fireRate) {
        return fireTimer >= fireRate;
    }

    public void resetFireTimer() {
        fireTimer = 0;
    }
}
