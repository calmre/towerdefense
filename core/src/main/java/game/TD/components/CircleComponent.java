package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

public class CircleComponent implements Component {
    public float radius;
    public Vector2 center;
    public float range;


    public CircleComponent(Vector2 center, float radius) {
        this.center = new Vector2(center);
        this.radius = radius;
        this.range = range;
    }
}
