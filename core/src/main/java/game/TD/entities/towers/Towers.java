package game.TD.entities.towers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;


public class Towers {
    private Texture texture;
    private float x, y;

    public Towers(float x, float y) {
        this.texture = new Texture("towers/basic_tower.png"); // Make sure this exists in assets
        this.x = x;
        this.y = y;
    }
    public void render(SpriteBatch batch) {
        batch.draw(texture, x, y);
    }

    public void dispose() {
        texture.dispose();
    }

}
