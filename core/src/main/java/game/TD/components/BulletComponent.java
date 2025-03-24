package game.TD.components;
import com.badlogic.ashley.core.Component;

public class BulletComponent implements Component {
    public float damage = 10f; // Damage per shot
    public boolean isActive = true; // If the bullet is still moving
}
