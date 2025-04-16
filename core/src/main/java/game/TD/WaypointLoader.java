package game.TD;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.TextureMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class WaypointLoader {
    public static List<Vector2> loadWaypoints(TiledMap map, String layerName) {
        List<Vector2> waypoints = new ArrayList<>();

        MapLayer layer = map.getLayers().get(layerName);
        if (layer == null) {
            System.err.println("Waypoint layer '" + layerName + "' not found in the map.");
            return waypoints;
        }

        // Collect all objects that have an index and coordinates
        List<MapObject> objects = new ArrayList<>();
        for (MapObject obj : layer.getObjects()) {
            if (obj.getProperties().containsKey("index") &&
                obj.getProperties().containsKey("x") &&
                obj.getProperties().containsKey("y")) {
                objects.add(obj);
            }
        }

        // Sort them based on the index property
        objects.sort(Comparator.comparingInt(o -> o.getProperties().get("index", Integer.class)));

        // Convert to Vector2 and store
        for (MapObject obj : objects) {
            float x = obj.getProperties().get("x", Float.class);
            float y = obj.getProperties().get("y", Float.class);
            waypoints.add(new Vector2(x, y));
        }

        return waypoints;
    }
}


