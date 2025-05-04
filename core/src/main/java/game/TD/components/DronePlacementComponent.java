package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

    public class DronePlacementComponent implements Component {
    public Vector2 origin = new Vector2(); // Tower center
    public float range;             // Radius from tower center
    public boolean requestPlacement = false; // Flag to trigger placement
    public boolean placementReady = false;



    public DronePlacementComponent(float range){
        this.range = range;
    }
    public Vector2 suggestedPosition = new Vector2();
}

