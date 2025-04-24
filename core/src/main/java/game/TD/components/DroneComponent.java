package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.targeting.TargetingMode;

public class DroneComponent implements Component {
    public TowerStats stats;
    public TowerComponent tc;
    public int level;
    public float fireTimer;
    public Entity targetEnemy;
    public TargetingMode targetingMode;

    public DroneComponent (TowerComponent tc, TowerStats stats){
        this.level = tc.level;
        this.fireTimer = 0f;
        this.targetEnemy = null;
        this.targetingMode = TargetingMode.FIRST;
    }

}
