package game.TD.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;

import game.TD.components.ShapeComponent;
import game.TD.utils.SpatialGrid;
import game.TD.BuildZoneManager;
import game.TD.components.DroneMakerComponent;
import game.TD.components.DronePlacementComponent;
import game.TD.components.PositionComponent;

import static com.badlogic.gdx.math.Intersector.overlaps;

public class DronePlacementSystem extends IteratingSystem {
    private final BuildZoneManager zoneManager;
    private static final float PLACEMENT_STEP = 30f;
    private static final float ANGLE_STEP = 0.5f;
    private static final float DRONE_RADIUS = 20f;
    private static final float MIN_DISTANCE_FROM_TOWER = 34f + DRONE_RADIUS;// 34 = tower base radius w
    public static final float DRONE_SPACING = DRONE_RADIUS * 2.2f; // Slightly tighter packing
    //  public SpatialGrid spatialGrid;
    private final Array<Vector2> activeDronePositions = new Array<>();

    public DronePlacementSystem(BuildZoneManager zoneManager) {
        super(Family.all(DronePlacementComponent.class, DroneMakerComponent.class).get());
        this.zoneManager = zoneManager;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {

        DronePlacementComponent dpc = entity.getComponent(DronePlacementComponent.class);


        if (!dpc.requestPlacement) return;

        DroneMakerComponent dmc = entity.getComponent(DroneMakerComponent.class);
        PositionComponent pc = entity.getComponent(PositionComponent.class);

        Vector2 bestPosition = findOptimalDronePosition(
            pc.center,
            dpc.range,
            dmc.droneGrid
        );
        if (bestPosition != null) {
            dpc.suggestedPosition = bestPosition;
            dpc.placementReady = true;
            dpc.requestPlacement = false;
            activeDronePositions.add(bestPosition);
            dmc.droneGrid.add(bestPosition); // Update this tower's grid
        }


    }

    public Vector2 findOptimalDronePosition(Vector2 origin, float range, SpatialGrid spatialGrid) {
        Array<Shape2D> nonBuildZones = zoneManager.getNonBuildZones();
        Vector2 bestPosition = null;
        float bestScore = -Float.MAX_VALUE;

        // Generate candidates using the pool
        Array<Vector2> candidates = generateCandidatePositions(origin, range);
        candidates.shuffle();

        for (Vector2 candidate : candidates) {
            /*Entity box = new Entity();
            box.add(new ShapeComponent(candidate, 0));
            getEngine().addEntity(box);*/

            if (!isPositionValid(origin, candidate, range, spatialGrid)) {
                continue;
            }
            if (doesDroneOverlapAnyZone(candidate)) {
                continue;
            }

            float score = calculateZoneCoverageScore(candidate, nonBuildZones);

            if (score > 0 && score > bestScore) {
                bestScore = score;
                // Create a NEW Vector2 to avoid pool dependency
                bestPosition = new Vector2(candidate);
            }
        }

        // FREE POOLED VECTORS HERE
        vectorPool.freeAll(candidates);
        candidates.clear();

        return bestPosition;
    }


    public boolean doesDroneOverlapAnyZone(Vector2 position) {
        if (zoneManager == null) {
            return false;
        }

        Circle droneArea = new Circle(position, DRONE_RADIUS);
        boolean isInBuildZone = false;

        // STEP 1: Check if the position is in ANY build zone (highest priority)
        if (zoneManager.getBuildZones() != null) {
            for (Shape2D zone : zoneManager.getBuildZones()) {
                if (zone instanceof Rectangle &&
                    Intersector.overlaps(droneArea, (Rectangle) zone)) {
                    isInBuildZone = true;
                    break;
                }
            }
        }
        if (!isInBuildZone && zoneManager.getNonBuildZones() != null) {
            for (Shape2D zone : zoneManager.getNonBuildZones()) {
                if (zone instanceof Polygon &&
                    circlePolygonOverlap(droneArea, (Polygon) zone)) {
                    return true; // Blocked by non-build zone
                }else if (zone instanceof Rectangle &&
                    Intersector.overlaps(droneArea, (Rectangle) zone)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean circlePolygonOverlap(Circle circle, Polygon polygon) {
        // First check bounding rectangle for quick rejection
        float[] vertices = polygon.getTransformedVertices();
        Rectangle bounds = polygon.getBoundingRectangle();
        if (!overlaps(circle, bounds)) return false;

        // Check if circle center is inside polygon
        if (Intersector.isPointInPolygon(vertices, 0, vertices.length, circle.x, circle.y)) {
            return true;
        }

        // Check if any polygon edge intersects the circle
        Vector2 circleCenter = new Vector2(circle.x, circle.y);
        float radius = circle.radius;
        for (int i = 0; i < vertices.length; i += 2) {
            int next = (i + 2) % vertices.length;
            float x1 = vertices[i];
            float y1 = vertices[i + 1];
            float x2 = vertices[next];
            float y2 = vertices[next + 1];

            if (Intersector.intersectSegmentCircle(
                new Vector2(x1, y1),
                new Vector2(x2, y2),
                circleCenter,
                radius)) {
                return true;
            }
        }

        // Check if circle is fully contained within polygon
        Vector2 edgePoint = new Vector2(circle.x + circle.radius, circle.y);
        return Intersector.isPointInPolygon(vertices, 0, vertices.length, edgePoint.x, edgePoint.y);
    }


    private float calculateZoneCoverageScore(Vector2 candidate, Array<Shape2D> zones) {
        Circle droneCircle = new Circle(candidate.x, candidate.y, DRONE_RADIUS);
        float score = 0f;

        for (Shape2D zone : zones) {
            if (zone instanceof Circle) {
                System.out.println("cir1");

                score += calculateOverlapArea(droneCircle, (Circle) zone);
            } else if (zone instanceof Rectangle) {
                System.out.println("rect1");

                score += calculateOverlapArea(droneCircle, (Rectangle) zone);
            } else if (zone instanceof Polygon) {
                score += calculatePolygonCoverage(droneCircle, (Polygon) zone);
            }
        }
        Gdx.app.log("Score",String.valueOf(score));
        return score;
    }


    private float calculateOverlapArea(Circle drone, Rectangle zone) {
        // Simplified area approximation
        float overlapWidth = Math.min(drone.x + drone.radius, zone.x + zone.width) -
            Math.max(drone.x - drone.radius, zone.x);
        float overlapHeight = Math.min(drone.y + drone.radius, zone.y + zone.height) -
            Math.max(drone.y - drone.radius, zone.y);

        return Math.max(0, overlapWidth * overlapHeight);
    }

    private float calculateOverlapArea(Circle c1, Circle c2) {
        // Convert all values to double for intermediate calculations
        double d = Vector2.dst(c1.x, c1.y, c2.x, c2.y);
        double r1 = c1.radius;
        double r2 = c2.radius;

        // No intersection
        if (d >= r1 + r2) return 0f;

        // One circle completely inside another
        if (d <= Math.abs(r1 - r2)) {
            double minRadius = Math.min(r1, r2);
            return (float) (Math.PI * minRadius * minRadius);
        }

        // Partial intersection
        double r1Sq = r1 * r1;
        double r2Sq = r2 * r2;

        double term1 = r1Sq * Math.acos((d * d + r1Sq - r2Sq) / (2 * d * r1));
        double term2 = r2Sq * Math.acos((d * d + r2Sq - r1Sq) / (2 * d * r2));
        double term3 = 0.5 * Math.sqrt(
            (-d + r1 + r2) *
                (d + r1 - r2) *
                (d - r1 + r2) *
                (d + r1 + r2)
        );
        return (float) (term1 + term2 - term3);
    }

    private float calculatePolygonCoverage(Circle drone, Polygon zone) {
        final int POINTS = 100; // much higher for better accuracy
        float coverage = 0f;

        float[] vertices = zone.getTransformedVertices();
        float cx = drone.x;
        float cy = drone.y;
        float r = drone.radius;

        for (int i = 0; i < POINTS; i++) {
            // Random point inside circle
            float t = 2 * MathUtils.PI * MathUtils.random();
            float u = MathUtils.random() + MathUtils.random();
            float rad = (u > 1) ? (2 - u) : u;
            float px = cx + r * rad * MathUtils.cos(t);
            float py = cy + r * rad * MathUtils.sin(t);

            if (Intersector.isPointInPolygon(vertices, 0, vertices.length, px, py)) {
                coverage += 1f;
            }
        }
        return (coverage / POINTS) * MathUtils.PI * r * r;
    }



    private final Pool<Vector2> vectorPool = new Pool<Vector2>() {
        @Override
        protected Vector2 newObject() {
            return new Vector2(); // Creates new Vector2 instances when the pool is empty
        }
    };


    private Array<Vector2> generateCandidatePositions(Vector2 origin, float range) {
        Array<Vector2> positions = new Array<>();

        // Generate positions in concentric circles
        for (float r = MIN_DISTANCE_FROM_TOWER; r <= range; r += PLACEMENT_STEP * (r / 100f)) {
            int pointsOnCircle = (int) (MathUtils.PI2 * r / PLACEMENT_STEP);
            float angleStep = MathUtils.PI2 / pointsOnCircle;

            for (float angle = 0; angle < MathUtils.PI2; angle += angleStep) {
                Vector2 pooledVector = vectorPool.obtain();
                pooledVector.set(
                    origin.x + MathUtils.cos(angle) * r,
                    origin.y + MathUtils.sin(angle) * r
                );
                positions.add(pooledVector);
            }
        }

        return positions;
    }


    private boolean isPositionValid(Vector2 origin, Vector2 candidate, float range, SpatialGrid spatialGrid) {
        // Check if within range
        float distToTowerSq = origin.dst2(candidate);
        if (distToTowerSq > range * range) {
            return false;
        }
        if (distToTowerSq < (MIN_DISTANCE_FROM_TOWER * 0.9f) * (MIN_DISTANCE_FROM_TOWER * 0.9f)) {
            return false;
        }

        Array<Vector2> nearby = spatialGrid.getNearby(candidate);
        float minAllowedDistSq = DRONE_SPACING * DRONE_SPACING;
        float bufferDistSq = minAllowedDistSq * 0.9f; // 10% buffer
        for (Vector2 pos : nearby) {
            float distanceSq = pos.dst2(candidate);
            if (distanceSq < bufferDistSq) {
                Gdx.app.log("PositionValidation",
                    String.format("Too close to drone at (%.1f,%.1f) - Distance:%.1f (Min: %.1f)",
                        pos.x, pos.y,
                        Math.sqrt(distanceSq),
                        Math.sqrt(minAllowedDistSq)));
                return false;
            }
        }
        return true;
    }

    public void addDronePosition(Vector2 position, Entity parentTower) {
        DroneMakerComponent dmc = parentTower.getComponent(DroneMakerComponent.class);

        Vector2 snappedPos = new Vector2(
            Math.round(position.x / 0.1f) * 0.1f,
            Math.round(position.y / 0.1f) * 0.1f
        );
        activeDronePositions.add(snappedPos);
        dmc.droneGrid.add(snappedPos);
    }
}
    /*public void removeDronePosition(Vector2 position) {

        boolean existedInGrid = spatialGrid.contains(position);
        boolean existedInList = activeDronePositions.contains(position, false);
        //Gdx.app.log("","");
        if (existedInGrid || existedInList) {
            Gdx.app.log("DroneRemoval",
                String.format("Removed (%.1f,%.1f) - existedInGrid:%b existedInList:%b",
                    position.x, position.y, existedInGrid, existedInList));
        }

        spatialGrid.remove(position);
        activeDronePositions.removeValue(position, false);


        if ((existedInGrid || existedInList) &&
            (spatialGrid.contains(position) || activeDronePositions.contains(position, false))) {
            Gdx.app.error("DroneRemoval", "Failed to completely remove position!");
            cleanupOrphanedPosition(position);
        }

    }

    private void cleanupOrphanedPosition(Vector2 position) {
        // More aggressive cleanup if needed
        Array<Vector2> toRemove = new Array<>();

        // Check spatial grid
        for (int x = 0; x < spatialGrid.gridWidth; x++) {
            for (int y = 0; y < spatialGrid.gridHeight; y++) {
                for (Vector2 pos : spatialGrid.grid[x][y]) {
                    if (pos.epsilonEquals(position, 0.1f)) {
                        toRemove.add(pos);
                    }
                }
            }
        }
        // Check active list
        for (Vector2 pos : activeDronePositions) {
            if (pos.epsilonEquals(position, 0.1f)) {
                toRemove.add(pos);
            }
        }
        // Perform cleanup
        for (Vector2 pos : toRemove) {
            spatialGrid.remove(pos);
            activeDronePositions.removeValue(pos, true); // exact match
        }
        if (toRemove.size > 0) {
            Gdx.app.debug("DroneRemoval",
                String.format("Cleaned up %d orphaned positions near (%.1f,%.1f)",
                    toRemove.size, position.x, position.y));
        }
    }


    public void debugGridContents() {
        Gdx.app.debug("GridDebug", "Active drone positions: " + activeDronePositions.size);
        for (Vector2 pos : activeDronePositions) {
            Gdx.app.debug("GridDebug", String.format("- (%.1f,%.1f)", pos.x, pos.y));
        }
    }

    public void reset() {
        spatialGrid.clear();
        activeDronePositions.clear();
        Gdx.app.debug("DronePlacement", "Cleared all drone positions");
    }

*/
