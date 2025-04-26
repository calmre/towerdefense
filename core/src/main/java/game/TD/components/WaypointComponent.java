package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Vector2;

import java.util.Collections;
import java.util.List;

public class WaypointComponent implements Component {
    public final List<Vector2> waypoints;
    public int currentIndex;

    public WaypointComponent(List<Vector2> waypoints) {
        if (waypoints == null || waypoints.isEmpty()) {
            this.waypoints = Collections.singletonList(new Vector2(0, 0)); // Fallback
        } else {
            this.waypoints = waypoints;
        }
        this.currentIndex = 0;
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
        if (currentIndex >= waypoints.size() - 1) return 0f; // Already at last waypoint
        Vector2 nextWaypoint = waypoints.get(currentIndex);
        return currentPosition.dst(nextWaypoint);
    }


}
