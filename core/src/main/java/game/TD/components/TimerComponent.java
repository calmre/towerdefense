package game.TD.components;

import com.badlogic.ashley.core.Component;

public class TimerComponent implements Component {
    public float remainingTime;

    public TimerComponent(float duration) {
        this.remainingTime = duration;
    }
}
