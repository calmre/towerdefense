package game.TD.event;

import game.TD.entities.enemies.EnemyType;

public class EnemyDeathEvent {
    public final EnemyType type;
    public final int goldValue;

    public EnemyDeathEvent(EnemyType type, int goldValue) {
        this.type = type;
        this.goldValue = goldValue;
    }

}
