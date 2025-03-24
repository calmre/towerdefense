package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

public class PositionComponent implements Component {
    public Vector2 position = new Vector2();
    public float rotation = 0f;  // Optional: For tower rotation or enemy facing direction

    public PositionComponent(float x, float y) {
        this.position.set(x, y);
    }
}
