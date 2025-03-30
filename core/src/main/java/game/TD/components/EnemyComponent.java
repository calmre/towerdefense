package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class EnemyComponent implements Component {
    public final float health;

    public EnemyComponent(float health) {
        this.health = health;
    }
}
