package game.TD.entities.enemies;

import java.util.EnumSet;

public enum EnemyType {
    BASIC("worm", 8, 200),
    GRUNT("crab", 17, 150,EnumSet.of(EnemyTag.ARMORED)),
    FAST("roach", 1, 500),
    BOSS("scorpion",20,100),
    AIR("locust",8,250,EnumSet.of(EnemyTag.FLYING)),
    AIR_GRUNT("beetle",2,150,EnumSet.of(EnemyTag.FLYING, EnemyTag.ARMORED)),
    AIR_FAST("butterfly",1,500,EnumSet.of(EnemyTag.FLYING)),
    AIR_BOSS("bee",30,100,EnumSet.of(EnemyTag.FLYING));

    public final String spriteName;
    public final float health;
    public final float speed;
    public final EnumSet<EnemyTag> tags;

    EnemyType(String spriteName, float health, float speed) {
        this(spriteName, health, speed, EnumSet.noneOf(EnemyTag.class));
    }

    EnemyType(String spriteName, float health, float speed, EnumSet<EnemyTag> tags) {
        this.spriteName = spriteName;
        this.health = health;
        this.speed = speed;
        this.tags = tags;
    }
}
