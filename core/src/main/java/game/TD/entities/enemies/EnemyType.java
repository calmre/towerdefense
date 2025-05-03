package game.TD.entities.enemies;

import java.util.EnumSet;

public enum EnemyType {
    BASIC("worm", 8, 200,null,4),
    GRUNT("crab", 17, 150,EnumSet.of(EnemyTag.ARMORED),8),
    FAST("roach", 1, 500,6),
    BOSS("scorpion",20,100,50),
    AIR("locust",8,250,EnumSet.of(EnemyTag.FLYING),6),
    AIR_GRUNT("beetle",2,150,EnumSet.of(EnemyTag.FLYING, EnemyTag.ARMORED),10),
    AIR_FAST("butterfly",1,500,EnumSet.of(EnemyTag.FLYING),8),
    AIR_BOSS("bee",30,100,EnumSet.of(EnemyTag.FLYING),70);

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
