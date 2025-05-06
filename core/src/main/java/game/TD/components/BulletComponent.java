package game.TD.components;
import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.Vector2;

import java.util.HashSet;
import java.util.Set;

public class BulletComponent implements Component {


    public BulletComponent() {}

        public int bulletID;

    // Base combat stats
    public float damage;       // Damage per shot
    public float health;       // Penetration count
    public boolean isActive = true;

    public Vector2 startPosition = new Vector2(); // Store the initial position
    public float maxRange;
    public Entity lastEnemyHit = null;

    public int shotID;
    public final float radius = 16f;

    public Entity towerEntity;

    // 🔥 Extra combat effects — NEW!
    public float slowMultiplier = 1f;   // 1 means no slow, <1 means slowed
    public int poisonDamage = 0;
    public float poisonInterval = 0f;
    public float slowDuration = 0f;     // How long the slow lasts

    // 🔥 For bomber bullets
    public int bombDamage = 0;
    public float bombRadius = 0f;
    public float spreadRadius = 0f;

    // 🔥 For ricochet bullets (snipers, etc.)
    public int ricochetCount = 0;

    // Constructor
    public BulletComponent(Vector2 startPosition, float maxRange, float damage, float health, int shotID) {
        this.startPosition.set(startPosition); // Copy initial position
        this.maxRange = maxRange;
        this.health = health;
        this.damage = damage;
        this.shotID = shotID;
    }
}

