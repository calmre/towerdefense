package game.TD.actors;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;

public class FloatingText extends Actor {
    private String text;
    private BitmapFont font;
    private Color color;
    private float duration = 1f; // seconds
    private float elapsed = 0;
    private Vector2 position;
    private float speed = 50f; // pixels per second

    public FloatingText(String text, BitmapFont font, Color color, Vector2 startPosition) {
        this.text = text;
        this.font = font;
        this.color = color;
        this.position = new Vector2(startPosition);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        elapsed += delta;
        position.y += speed * delta;

        if (elapsed >= duration) {
            remove(); // Remove from stage when duration expires
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        Color oldColor = font.getColor();
        font.setColor(color);
        font.draw(batch, text, position.x, position.y);
        font.setColor(oldColor);
    }
}
