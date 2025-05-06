package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Engine;

import java.util.HashSet;
import java.util.Set;

public class HealthComponent implements Component {
    public float health;
    public boolean isDead = false;

    public Set<Integer> hitByBulletIDs = new HashSet<>();
    public boolean markedForRemoval = false;

    public HealthComponent (){}

    public HealthComponent(float health) {
        this.health = health;
    }

    public void takeDamage(float damage) {

        health -= damage;
        if (health <= 0) {
            isDead = true;
        }
    }


    public void resetHitTracker() {
        hitByBulletIDs.clear();
    }
}
