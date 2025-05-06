package game.TD.components;
import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WaypointComponent implements Component {

    public List<Vector2> waypoints;  // Remove final to allow reassignment
    public int currentIndex;

    public WaypointComponent() {
        this.waypoints = new ArrayList<>(); // Always initialize
        this.currentIndex = 0;
    }

    public WaypointComponent(List<Vector2> waypoints) {
        this();
        if (waypoints != null && !waypoints.isEmpty()) {
            this.waypoints.addAll(waypoints);
        } else {
            this.waypoints.add(new Vector2(0, 0)); // Fallback
        }
    }

    public Vector2 getCurrentTarget() {
        return waypoints.get(Math.min(currentIndex, waypoints.size() - 1));
    }

    public boolean advanceToNextWaypoint() {
        if (currentIndex < waypoints.size() - 1) {
            currentIndex++;
            return true;
        }
        return false;
    }

    public float getDistanceToNext(Vector2 currentPosition) {
        if (currentIndex >= waypoints.size() - 1) return 0f;
        Vector2 nextWaypoint = waypoints.get(currentIndex);
        return currentPosition.dst(nextWaypoint);
    }
}
