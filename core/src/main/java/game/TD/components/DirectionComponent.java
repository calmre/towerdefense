package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

public class DirectionComponent implements Component {
    public Vector2 direction;

    public DirectionComponent() {
        this.direction = new Vector2();  // ADD THIS!!
    }

    public DirectionComponent(Vector2 dir) {
        this.direction = new Vector2(dir).nor(); // Normalize to ensure consistent movement
    }
}
