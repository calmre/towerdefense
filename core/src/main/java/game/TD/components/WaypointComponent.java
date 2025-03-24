package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;
import java.util.List;

public class WaypointComponent implements Component {
    public List<Vector2> waypoints;
    public int currentIndex = 0; // Tracks the next waypoint to move to

    public WaypointComponent(List<Vector2> waypoints) {
        this.waypoints = waypoints;
    }
}
