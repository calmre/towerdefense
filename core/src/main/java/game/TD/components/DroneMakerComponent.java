package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.utils.Array;
import game.TD.systems.DronePlacementSystem;
import game.TD.utils.SpatialGrid;

public class DroneMakerComponent implements Component {
    public int maxDrones;
    public Array<Entity> activeDrones = new Array<>();
    public SpatialGrid droneGrid;

    public DroneMakerComponent(int maxDrones) {

        this.maxDrones = maxDrones;

    }
}
