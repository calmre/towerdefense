package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class EnemyComponent implements Component {
    public float health;
    public boolean isDead = false;
    public TextureRegion sprite; // Optional: for rendering enemy texture

    public EnemyComponent(float health) {
        this.health = health;

    }


}
