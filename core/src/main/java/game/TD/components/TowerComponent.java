package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import game.TD.entities.towers.TowerType;

public class TowerComponent implements Component {
    private TowerType type;
    private float range;
    private float fireRate;
    private int damage;
    public float fireTimer;
    private Entity targetEnemy; // Defaults to null

    public TowerComponent(TowerType type, float range, float fireRate, int damage) {
        this.type = type;
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.fireTimer = 0;
        this.targetEnemy = null;
    }

    // Getters
    public TowerType getType() {
        return type;
    }

    public void setTargetEnemy(){
        this.targetEnemy = targetEnemy;
    }

    public float getRange() {
        return range;
    }

    public float getFireRate() {
        return fireRate;
    }

    public int getDamage() {
        return damage;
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

    public boolean canFire() {
        return fireTimer >= fireRate;
    }

    public void resetFireTimer() {
        fireTimer = 0;
    }
}
