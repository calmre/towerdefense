package game.TD.components;
import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.math.Vector2;

import java.util.HashSet;
import java.util.Set;

public class BulletComponent implements Component {
    public int bulletID;
    public float damage; // Damage per shot
    public float health;
    public boolean isActive = true;
    public Vector2 startPosition = new Vector2();; // Store the initial position
    public float maxRange;
    public Entity lastEnemyHit = null;


    // NEW flag

    public int shotID;
    public final float radius = 16f;
    public Entity towerEntity; // <-- Add this line


    public BulletComponent(Vector2 startPosition, float maxRange,float damage,float health,int shotID) {
        this.startPosition.set(startPosition); // Copy initial position
        this.maxRange = maxRange;
        this.health = health;
        this.damage = damage;
        this.shotID = shotID;
    }




}
