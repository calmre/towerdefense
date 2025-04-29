package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;

public class PoisonComponent implements Component {
    public float duration;
    public float timer = 0;
    public int dot;
    public float interval;

    public PoisonComponent(int dot, float duration, float interval) {
        this.dot = dot;
        this.duration = duration;
        this.interval = interval;
    }

    public void resetTimer(){
        this.timer = 0;
    }
}

