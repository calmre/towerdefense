package game.TD.components;

import com.badlogic.ashley.core.Component;

public class TimerComponent implements Component {
    public float duration;        // Total time
    public float remainingTime;   // Time left
    public boolean isActive;      // Whether the timer is currently counting

    public TimerComponent(float duration) {
        this.duration = duration;
        this.remainingTime = duration;
        this.isActive = true;
    }

    public void reset() {
        this.remainingTime = duration;
        this.isActive = true;
    }

    public void stop() {
        this.isActive = false;
    }

    public void start() {
        this.isActive = true;
    }
}
