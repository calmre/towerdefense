package game.TD.components;
import com.badlogic.ashley.core.Component;

public class EnemyComponent implements Component {
    public float health ; // Enemy HP

    public EnemyComponent(float health) {
        this.health = health;
    }
}
