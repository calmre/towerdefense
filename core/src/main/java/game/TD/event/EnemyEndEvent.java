package game.TD.event;

import game.TD.entities.enemies.EnemyType;

public class EnemyEndEvent {
    public final float enemyHp;

    public EnemyEndEvent(float enemyHp){
        this.enemyHp = enemyHp;
    }
}



