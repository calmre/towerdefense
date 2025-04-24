package game.TD.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.Array;
import game.TD.BuildZoneManager;
import game.TD.components.DroneMakerComponent;
import game.TD.components.DronePlacementComponent;

public class DronePlacementSystem extends IteratingSystem {
    private final BuildZoneManager zoneManager;
    private static final float STEP = 20f;
    private static final float DRONE_RADIUS = 24f;

    public DronePlacementSystem(BuildZoneManager zoneManager) {
        super(Family.all(DronePlacementComponent.class, DroneMakerComponent.class).get());
        this.zoneManager = zoneManager;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        DronePlacementComponent dpc = entity.getComponent(DronePlacementComponent.class);
        DroneMakerComponent dmc = entity.getComponent(DroneMakerComponent.class);

        //System.out.println(!dpc.requestPlacement);

        if (!dpc.requestPlacement) return;

        // Find the best drone placement using backtracking and return a single best position
        Vector2 bestPosition = findBestPlacement(dpc.origin, dpc.range, dmc.maxDrones);
        if (bestPosition != null) {
            dpc.suggestedPosition = bestPosition;  // Pass the best position to the component
            dpc.placementReady = true;     // ✅ Mark ready
            dpc.requestPlacement = false;         // Mark placement as completed
        }
    }


    public Vector2 findBestPlacement(Vector2 origin, float range, int maxDrones) {
        BestResult result = new BestResult();
        backtrack(origin, range, 0, new Array<>(), maxDrones, result);
        return result.position;
    }


    private void backtrack(Vector2 origin, float range, int depth, Array<Vector2> current,
                           int maxDrones, BestResult result) {

        if (depth == maxDrones) {
            float score = scoreCoverage(current);
            if (score > result.score) {
                result.score = score;
                result.position = new Vector2(current.get(0));  // Copy!
            }
            return;
        }

        for (float angle = 0; angle < MathUtils.PI2; angle += 0.5f) {
            for (float r = 30f; r <= range; r += STEP) {
                float x = origin.x + MathUtils.cos(angle) * r;
                float y = origin.y + MathUtils.sin(angle) * r;
                Vector2 candidate = new Vector2(x, y);

                if (!withinCircle(origin, candidate, range) || overlaps(candidate, current)) continue;

                current.add(candidate);
                backtrack(origin, range, depth + 1, current, maxDrones, result);
                current.pop();
            }
        }
    }


    private boolean withinCircle(Vector2 origin, Vector2 point, float radius) {
        return origin.dst2(point) <= radius * radius;
    }

    private boolean overlaps(Vector2 candidate, Array<Vector2> placed) {
        for (Vector2 p : placed) {
            if (p.dst2(candidate) < DRONE_RADIUS * DRONE_RADIUS * 4f) return true;
        }
        return false;
    }

    private float scoreCoverage(Array<Vector2> drones) {
        float score = 0f;
        // Score based on coverage of non-build zones
        for (Shape2D zone : zoneManager.getNonBuildZones()) {
            for (Vector2 drone : drones) {
                if (contains(zone, drone)) {
                    score += 1f;
                    break; // Only count once per zone
                }
            }
        }
        return score;
    }

    private boolean contains(Shape2D shape, Vector2 point) {
        if (shape instanceof Rectangle) {
            return ((Rectangle) shape).contains(point);
        } else if (shape instanceof Circle) {
            return ((Circle) shape).contains(point);
        }
        return false;
    }

    private static class BestResult {
        float score = -1f;
        Vector2 position = null;
    }
}
