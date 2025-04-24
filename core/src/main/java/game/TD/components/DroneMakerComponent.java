package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.utils.Array;

public class DroneMakerComponent implements Component {
    public float spawnInterval;
    public float timeSinceLastSpawn = 29f;
    public int maxDrones;
    public Array<Entity> activeDrones = new Array<>();

    public DroneMakerComponent (float spawnInterval,int maxDrones){
        this.spawnInterval = spawnInterval;
        this.maxDrones = maxDrones;

    }
}
