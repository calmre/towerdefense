package game.TD.components;

import com.badlogic.ashley.core.Component;
import java.util.HashSet;
import java.util.Set;

public class EnemyComponent implements Component {
    private Set<Integer> bulletHits;  // To store unique Bullet IDs

    public EnemyComponent() {
        bulletHits = new HashSet<>();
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
