package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.utils.Array;

public class DroneMakerComponent implements Component {
    public float spawnInterval;
    public int maxDrones;
    public Array<Entity> activeDrones = new Array<>();
    public Array<Float> spawnTimers = new Array<>();

    public DroneMakerComponent(float spawnInterval, int maxDrones) {
        this.spawnInterval = spawnInterval;
        this.maxDrones = maxDrones;

        // Each slot gets its own timer (initialized high to spawn immediately)
        for (int i = 0; i < maxDrones; i++) {
            spawnTimers.add(spawnInterval-1f);
        }
    }
}
