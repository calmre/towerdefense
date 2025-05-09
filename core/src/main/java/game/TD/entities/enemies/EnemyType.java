package game.TD.entities.enemies;

import java.util.EnumSet;

public enum EnemyType {
    BASIC("worm",1, 200,8),
    GRUNT("crab", 2, 150,EnumSet.of(EnemyTag.ARMORED),16),
    FAST("roach", 1, 500,12),
    BOSS("scorpion",80,100,100),
    AIR("locust",1,250,EnumSet.of(EnemyTag.FLYING),12),
    AIR_GRUNT("beetle",2,150,EnumSet.of(EnemyTag.FLYING, EnemyTag.ARMORED),18),
    AIR_FAST("butterfly",1,500,EnumSet.of(EnemyTag.FLYING),16),
    AIR_BOSS("bee",120,100,EnumSet.of(EnemyTag.FLYING),150);


    public final String spriteName;
    public final float health;
    public final float speed;
    public final EnumSet<EnemyTag> tags;
    public final int gold;

    EnemyType(String spriteName, float health, float speed,int gold) {
        this(spriteName, health, speed, EnumSet.noneOf(EnemyTag.class),gold);
    }

    EnemyType(String spriteName, float health, float speed, EnumSet<EnemyTag> tags, int gold) {
        this.spriteName = spriteName;
        this.health = health;
        this.speed = speed;
        this.tags = tags;
        this.gold = gold;
    }
}
