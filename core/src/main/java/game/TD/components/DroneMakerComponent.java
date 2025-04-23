package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.utils.Array;

public class DroneMakerComponent implements Component {
    public float spawnInterval = 5f;
    public float timeSinceLastSpawn = 0f;
    public int maxDrones = 2;
    public Array<Entity> activeDrones = new Array<>();
}
