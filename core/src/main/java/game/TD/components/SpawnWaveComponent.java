package game.TD.components;

import com.badlogic.ashley.core.Component;

public class SpawnWaveComponent implements Component {
    public int wave;

    public SpawnWaveComponent(int wave) {
        this.wave = wave;
    }
}
