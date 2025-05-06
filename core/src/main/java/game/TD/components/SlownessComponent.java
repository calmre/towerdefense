package game.TD.components;

import com.badlogic.ashley.core.Component;

public class SlownessComponent implements Component {
    public float duration = 0;
    public float timer = 0;
    public float slowMultiplier;

    public SlownessComponent(float slowMultiplier, float duration) {
        this.slowMultiplier = slowMultiplier;
        this.duration = duration;
    }

    public void resetTimer(){
        this.timer = 0;
    }
}
