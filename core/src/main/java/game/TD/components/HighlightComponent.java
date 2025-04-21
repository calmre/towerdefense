package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;

public class HighlightComponent implements Component {
    public Color highlightColor;
    public Vector2 position;
    public Sprite sprite;
    public Entity target;
    // Constructor that sets the color to yellow by default
    public HighlightComponent(Vector2 position, Sprite sprite) {
        this.highlightColor = Color.YELLOW; // Yellow color for highlight
        this.position = position;
        this.sprite = sprite;
    }
    // Optionally, you can add methods to update or change the color if needed
    public HighlightComponent(Entity target) {
        this.target = target;
    }
}
