package game.TD.components;

import com.badlogic.ashley.core.Component;
import game.TD.entities.enemies.EnemyType;

import java.util.HashSet;
import java.util.Set;

public class EnemyComponent implements Component {
    private Set<Integer> bulletHits;  // To store unique Bullet IDs
    public EnemyType type;  // REMOVE final to allow resetting
    public float hitFlashTimer = 0f;

    public EnemyComponent() {
        bulletHits = new HashSet<>(); // Always initialize
        this.type = null; // Will set later in the reset function
    }

    public EnemyComponent(EnemyType type) {
        this();
        this.type = type;
    }

    // Check if the enemy has already been hit by a specific bullet
    public boolean hasBulletHit(int bulletID) {
        return bulletHits.contains(bulletID);
    }

    // Add the bullet ID to the list of hits
    public void addBulletHit(int bulletID) {
        bulletHits.add(bulletID);
    }

    public void resetHits() {
        bulletHits.clear();
    }
}
