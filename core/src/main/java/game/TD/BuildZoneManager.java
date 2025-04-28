package game.TD;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Shape2D;
import com.badlogic.gdx.utils.Array;
import game.TD.components.PositionComponent;
import game.TD.components.TowerComponent;

import java.util.ArrayList;
import java.util.List;

public class BuildZoneManager {
    private final Array<Shape2D> buildZones = new Array<>();
    private final Array<Shape2D> nonBuildZones = new Array<>();
    private Engine engine;

    public BuildZoneManager(TiledMap map, Engine engine) {
        loadZones(map, "buildZone", buildZones);
        loadZones(map, "nonbuildZone", nonBuildZones);
        this.engine = engine;
    }

    private void loadZones(TiledMap map, String layerName, Array<Shape2D> container) {
        MapLayer layer = map.getLayers().get(layerName);
        if (layer == null) return;

        for (MapObject obj : layer.getObjects()) {
            if (obj instanceof PolygonMapObject) {
                Polygon polygon = ((PolygonMapObject) obj).getPolygon();
                container.add(polygon);
            } else if (obj instanceof RectangleMapObject) {
                Rectangle rect = ((RectangleMapObject) obj).getRectangle();
                container.add(rect);
            }
        }
    }

    public boolean isBuildable(float x, float y) {
        // 1. Check build zones first (override)
        for (Shape2D zone : buildZones) {
            if (contains(zone, x, y)) return true;
        }

        // 2. Check non-build zones
        for (Shape2D zone : nonBuildZones) {
            if (contains(zone, x, y)) return false;
        }

        // 3. Default to buildable
        return true;
    }

    private boolean contains(Shape2D shape, float x, float y) {
        if (shape instanceof Rectangle) {
            return ((Rectangle) shape).contains(x, y);
        } else if (shape instanceof Polygon) {
            return Intersector.isPointInPolygon(((Polygon) shape).getTransformedVertices(), 0,
                ((Polygon) shape).getTransformedVertices().length, x, y);
        }
        return false;
    }

    public boolean isBuildableCircle(float centerX, float centerY, float radius) {
        // Check if any point along the circle edge touches a non-build zone
        final int NUM_SEGMENTS = 16; // increase for more precision
        for (int i = 0; i < NUM_SEGMENTS; i++) {
            float angle = (float)(2 * Math.PI * i / NUM_SEGMENTS);
            float x = centerX + radius * (float)Math.cos(angle);
            float y = centerY + radius * (float)Math.sin(angle);

            if (!isBuildable(x, y)) {
                return false;
            }
        }
        return true;
    }

    public boolean isCollidingWithTower(float x, float y, float radius) {
        for (Entity entity : engine.getEntities()) {
            TowerComponent tower = entity.getComponent(TowerComponent.class);
            PositionComponent position = entity.getComponent(PositionComponent.class);

            if (tower != null && position != null) {
                float dx = position.center.x - x;
                float dy = position.center.y - y;
                float distanceSquared = dx * dx + dy * dy;


                float otherRadius = 32f; // Or tower.radius if you store it in the component
                float combinedRadius = radius + otherRadius;
                float combinedRadiusSquared = combinedRadius * combinedRadius;


                if (distanceSquared < combinedRadiusSquared) {
                    return true; // Collision detected
                }
            }
        }
        return false;
    }

    public Array<Shape2D> getNonBuildZones(){
        return nonBuildZones;
    }
    public Array<Shape2D> getBuildZones(){
        return buildZones;
    }
}


