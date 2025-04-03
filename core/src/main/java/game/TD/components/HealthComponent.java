package game.TD.components;

import com.badlogic.ashley.core.Component;

public class HealthComponent implements Component {
    public float health;
    public boolean isDead = false;

    public HealthComponent(float health) {
        this.health = health;
    }

    public void takeDamage(float damage) {
        health -= damage;
        if (health <= 0) {
            isDead = true;
        }
    }
}
