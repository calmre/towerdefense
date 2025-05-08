package game.TD.event;

import com.badlogic.ashley.core.Entity;
import game.TD.entities.enemies.EnemyType;

public class EnemyDeathEvent {
    public final EnemyType type;
    public final int goldValue;
    public Entity tower;

    public EnemyDeathEvent(EnemyType type, int goldValue) {
        this.type = type;
        this.goldValue = goldValue;
    }

    public void setTower(Entity tower){
        this.tower = tower;
    }

}
