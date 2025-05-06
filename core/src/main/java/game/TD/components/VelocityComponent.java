package game.TD.components;
import com.badlogic.ashley.core.Component;

public class VelocityComponent implements Component {
    public float speed;
    public float originalSpeed;

    public VelocityComponent() {}

    public VelocityComponent(float speed) {
        this.speed = speed;
        this.originalSpeed = speed;
    }
}

