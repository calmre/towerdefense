package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

public class HitboxComponent implements Component {
    public float radius; // how big the hitbox is
    public Vector2 offset = new Vector2(); // optional, relative to sprite center

    public HitboxComponent(){}

    public HitboxComponent(float radius) {
        this.radius = radius;
    }

    public HitboxComponent(float radius, Vector2 offset) {
        this.radius = radius;
        this.offset = offset;
    }
}
