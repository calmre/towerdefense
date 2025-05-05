package game.TD.components;

import com.badlogic.ashley.core.Component;
import game.TD.entities.enemies.EnemyType;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class EnemyComponent implements Component {
    private Set<Integer> bulletHits;  // To store unique Bullet IDs
    public final EnemyType type;
    public float hitFlashTimer = 0f;

    public EnemyComponent(EnemyType type) {
        bulletHits = new HashSet<>();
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
