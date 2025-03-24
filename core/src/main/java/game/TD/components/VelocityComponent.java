package game.TD.components;
import com.badlogic.ashley.core.Component;

public class VelocityComponent implements Component {
    public float speed; // Scalar speed

    public VelocityComponent(float speed) {
        this.speed = speed;
    }
}
