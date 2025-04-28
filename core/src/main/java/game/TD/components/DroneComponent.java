package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.targeting.TargetingMode;

public class DroneComponent implements Component {
    public TowerStats stats;
    public TowerComponent tc;
    public int level,bulletHp,bulletCount,damage;
    public float fireTimer;
    public Entity targetEnemy;
    public TargetingMode targetingMode;
    public float range,fireRate;


    public DroneComponent () {
        this.fireTimer = 0f;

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


