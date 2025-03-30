package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;
import java.util.List;

public class WaypointComponent implements Component {
    public List<Vector2> waypoints;
    public int currentIndex = 0;

    public WaypointComponent(List<Vector2> waypoints) {
        this.waypoints = waypoints;
    }

    public Vector2 getCurrentTarget() {
        if (waypoints == null || waypoints.isEmpty() || currentIndex >= waypoints.size()) {
            return new Vector2(0, 0); // Default position or handle properly
        }
        return waypoints.get(currentIndex);
    }


    public boolean advanceToNextWaypoint() {
        if (currentIndex < waypoints.size() - 1) {
            currentIndex++;
            return true;
        }
        return false;
    }
}
