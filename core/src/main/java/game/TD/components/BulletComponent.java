package game.TD.components;
import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

public class BulletComponent implements Component {
    public int bulletID;
    public float damage; // Damage per shot
    public float health;
    public boolean isActive = true;
    public Vector2 startPosition = new Vector2();; // Store the initial position
    public float maxRange;
    public boolean isBomber; // NEW flag
    public float bombRadius;
    public int bombDamage;
    public int shotID;

    public BulletComponent(Vector2 startPosition, float maxRange,float damage,float health,int shotID) {
        this.startPosition.set(startPosition); // Copy initial position
        this.maxRange = maxRange;
        this.health = health;
        this.damage = damage;
        this.shotID = shotID;

    }
    public BulletComponent(Vector2 startPosition, float maxRange,int bombDamage,float bombRadius,float health,int shotID) {
        this.startPosition.set(startPosition); // Copy initial position
        this.maxRange = maxRange;
        this.health = health;
        this.isBomber = true;
        this.bombRadius = bombRadius;
        this.bombDamage = bombDamage;
        this.shotID = shotID;


    }


}
