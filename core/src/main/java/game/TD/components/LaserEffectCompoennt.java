package game.TD.components;
import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;


public class LaserEffectCompoennt implements Component{
    public Vector2 position;
    public float range;
    public float duration; // Duration in seconds
    public float elapsedTime = 0f;

    public LaserEffectCompoennt(Vector2 position, float range,float duration) {
        this.position = new Vector2(position);
        this.range = range;
        this.duration = duration;
    }
}



