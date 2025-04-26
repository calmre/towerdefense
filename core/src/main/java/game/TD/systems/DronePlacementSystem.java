package game.TD.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.Array;
import game.TD.BuildZoneManager;
import game.TD.components.DroneMakerComponent;
import game.TD.components.DronePlacementComponent;
import game.TD.components.PositionComponent;

public class DronePlacementSystem extends IteratingSystem {
    private final BuildZoneManager zoneManager;
    private static final float PLACEMENT_STEP = 10f;
    private static final float ANGLE_STEP = 0.5f;
    private static final float DRONE_RADIUS = 20f;
    private static final float MIN_DISTANCE_FROM_TOWER = 34f + DRONE_RADIUS;
    private static final float DRONE_SPACING = DRONE_RADIUS * 2f;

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

        Vector2 bestPosition = findOptimalDronePosition(pc.center, dpc.range);

        if (bestPosition != null) {
            dpc.suggestedPosition = bestPosition;
            dpc.placementReady = true;
            dpc.requestPlacement = false;
            activeDronePositions.add(bestPosition);
        }
    }

    public void notifyDroneRemoved(Vector2 position) {
        activeDronePositions.removeValue(position, false);
    }

    public Vector2 findOptimalDronePosition(Vector2 origin, float range) {
        Array<Shape2D> nonBuildZones = zoneManager.getNonBuildZones();
        Vector2 bestPosition = null;
        float bestScore = -Float.MAX_VALUE;

        // Generate and evaluate candidate positions
        Array<Vector2> candidates = generateCandidatePositions(origin, range);
        candidates.shuffle();

        for (Vector2 candidate : candidates) {
            if (!isPositionValid(origin, candidate, range)) continue;

            // Strict non-build zone check (with drone radius)
            if (doesDroneOverlapAnyZone(candidate)) continue;

            float score = calculateZoneCoverageScore(candidate, nonBuildZones);

            // Only consider positions that cover at least some non-build zone area
            if (score > 0 && score > bestScore) {
                bestScore = score;
                bestPosition = candidate;
            }
        }

        return bestPosition;
    }

    public boolean doesDroneOverlapAnyZone(Vector2 position) {
        if (zoneManager.getNonBuildZones() == null) return false;

        Circle droneArea = new Circle(position, DRONE_RADIUS);
        for (Shape2D zone : zoneManager.getNonBuildZones()) {
            if (zone instanceof Rectangle && Intersector.overlaps(droneArea, (Rectangle)zone)) {
                return true;
            }
            if (zone instanceof Circle && Intersector.overlaps(droneArea, (Circle)zone)) {
                return true;
            }
        }
        return false;
    }

    private float calculateZoneCoverageScore(Vector2 position, Array<Shape2D> zones) {
        float score = 0f;
        Circle droneRange = new Circle(position, DRONE_RADIUS);

        for (Shape2D zone : zones) {
            if (zone instanceof Rectangle) {
                Rectangle rect = (Rectangle)zone;
                if (Intersector.overlaps(droneRange, rect)) {
                    // Add score proportional to coverage
                    score += 1f + calculateOverlapArea(droneRange, rect);
                }
            }
            else if (zone instanceof Circle) {
                Circle other = (Circle)zone;
                if (Intersector.overlaps(droneRange, other)) {
                    score += 1f + calculateOverlapArea(droneRange, other);
                }
            }
        }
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
            return (float)(Math.PI * minRadius * minRadius);
        }

        // Partial intersection
        double r1Sq = r1 * r1;
        double r2Sq = r2 * r2;

        double term1 = r1Sq * Math.acos((d*d + r1Sq - r2Sq)/(2*d*r1));
        double term2 = r2Sq * Math.acos((d*d + r2Sq - r1Sq)/(2*d*r2));
        double term3 = 0.5 * Math.sqrt(
            (-d + r1 + r2) *
                (d + r1 - r2) *
                (d - r1 + r2) *
                (d + r1 + r2)
        );
        return (float)(term1 + term2 - term3);
    }



    private Array<Vector2> generateCandidatePositions(Vector2 origin, float range) {
        Array<Vector2> positions = new Array<>();

        // Generate positions in concentric circles
        for (float r = MIN_DISTANCE_FROM_TOWER; r <= range; r += PLACEMENT_STEP) {
            int pointsOnCircle = (int)(MathUtils.PI2 * r / PLACEMENT_STEP);
            float angleStep = MathUtils.PI2 / pointsOnCircle;

            for (float angle = 0; angle < MathUtils.PI2; angle += angleStep) {
                positions.add(new Vector2(
                    origin.x + MathUtils.cos(angle) * r,
                    origin.y + MathUtils.sin(angle) * r
                ));
            }
        }

        return positions;
    }


    private boolean isPositionValid(Vector2 origin, Vector2 candidate, float range) {
        // Check if within range
        if (origin.dst2(candidate) > range * range) return false;

        // Check minimum distance from tower
        if (origin.dst2(candidate) < MIN_DISTANCE_FROM_TOWER * MIN_DISTANCE_FROM_TOWER) {
            return false;
        }

        // Check against other active drones
        for (Vector2 existingPos : activeDronePositions) {
            if (existingPos.dst2(candidate) < DRONE_SPACING * DRONE_SPACING) {
                return false;
            }
        }

        return true;
    }



}
