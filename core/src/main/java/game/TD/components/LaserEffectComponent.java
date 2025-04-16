package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

public class LaserEffectComponent implements Component {
    public Vector2 position;       // Starting point (barrel tip)
    public Vector2 direction;      // Normalized direction vector
    public float range;            // How far to extend the beam
    public float duration;         // Duration in seconds
    public float elapsedTime = 0f;

    public LaserEffectComponent(Vector2 position, Vector2 direction, float range, float duration) {
        this.position = new Vector2(position);
        this.direction = new Vector2(direction).nor();
        this.range = range;
        this.duration = duration;
    }
}
