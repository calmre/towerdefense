package game.TD.components;

import com.badlogic.ashley.core.Component;
import game.TD.entities.towers.TowerType;

public class TowerComponent implements Component {

    public TowerType type;
    public float range;
    public float fireRate;
    public int damage;
    public float fireTimer;  // <-- Add this line


    public TowerComponent(TowerType type, float range, float fireRate, int damage) {
        this.type = type;
        this.range = range;
        this.fireRate = fireRate;
        this.fireTimer = 0;
        this.damage = damage;
    }
}
