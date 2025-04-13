package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import game.TD.entities.towers.TowerType;

public class TowerComponent implements Component {
    public TowerType type;
    public float range;
    public float fireRate;
    public int damage;
    public int bulletHp;
    public int level;
    public float fireTimer;
    public Entity targetEnemy;
    public float bombRadius;
    public int bombDamage;

    public TowerComponent(TowerType type, float range, float fireRate, int damage, int bulletHp, int level) {
        this.type = type;
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.bulletHp = bulletHp;
        this.level = level;
        this.fireTimer = 0f;
        this.targetEnemy = null;

    }
    //FOR THUMPER
    public TowerComponent(TowerType type, float bombRadius, int bombDamage,float fireRate,int level) {
        this.type = type;
        this.range = bombRadius;
        this.bombRadius = bombRadius;
        this.bombDamage = bombDamage;
        this.fireRate = fireRate;
        this.fireTimer = 0f;
        this.level = level;
        this.targetEnemy = null;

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
