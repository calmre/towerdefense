package game.TD.components;
import com.badlogic.ashley.core.Component;

public class VelocityComponent implements Component {
    public float speed;
    public float originalSpeed;

    public VelocityComponent() {
        speed = 0;
        originalSpeed = 0;
    }
    public VelocityComponent(float speed) {
        this.speed = speed;
        this.originalSpeed = speed;
    }
}

