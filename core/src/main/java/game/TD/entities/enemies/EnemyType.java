package game.TD.entities.enemies;

import java.util.EnumSet;

public enum EnemyType {
    BASIC("worm", 1, 200),
    GRUNT("crab", 2, 150,EnumSet.of(EnemyTag.ARMORED)),
    FAST("beetle", 1, 500),
    AIR("locust",1,250,EnumSet.of(EnemyTag.FLYING));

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
