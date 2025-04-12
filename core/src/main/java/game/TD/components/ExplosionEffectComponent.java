package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

public class ExplosionEffectComponent implements Component {
    public Vector2 position;
    public float radius;
    public float duration = 0.5f; // Duration in seconds
    public float elapsedTime = 0f;

    public ExplosionEffectComponent(Vector2 position, float radius) {
        this.position = new Vector2(position);
        this.radius = radius;
    }
}
