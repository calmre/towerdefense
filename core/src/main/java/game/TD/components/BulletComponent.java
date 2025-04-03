package game.TD.components;
import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

public class BulletComponent implements Component {
    public float damage = 1; // Damage per shot
    public boolean isActive = true;
    public Vector2 startPosition = new Vector2();; // Store the initial position
    public float maxRange;

    public BulletComponent(Vector2 startPosition, float maxRange) {
        this.startPosition.set(startPosition); // Copy initial position
        this.maxRange = maxRange;
    }
}
