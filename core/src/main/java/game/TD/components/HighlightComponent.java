package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;

public class HighlightComponent implements Component {
    public boolean isHovered = false;
    public Color highlightColor = Color.YELLOW.cpy();
    public float thickness = 1.0f; // In pixels (or texel units depending on shader)

    public HighlightComponent() {}

    public HighlightComponent(Color color, float thickness) {
        this.highlightColor = color.cpy();
        this.thickness = thickness;
    }
}


