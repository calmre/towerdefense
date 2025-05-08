package game.TD.actors;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;

public class RangeCircleActor extends Actor {
    private final Vector2 center;
    private float radius;

    public RangeCircleActor(Vector2 center, float radius) {
        this.center = center;
        this.radius = radius;
        setBounds(center.x - radius, center.y - radius, radius * 2, radius * 2);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {

        ShapeRenderer shapeRenderer = new ShapeRenderer();
        batch.end();
        shapeRenderer.setColor(0, 1, 0, 0.5f);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.circle(center.x, center.y, radius);
        shapeRenderer.end();
        batch.begin();
    }

    public void updatePosition(float x, float y, float radius) {
        center.set(x, y);
        this.radius = radius;
        setBounds(x - radius, y - radius, radius * 2, radius * 2);
    }
}

