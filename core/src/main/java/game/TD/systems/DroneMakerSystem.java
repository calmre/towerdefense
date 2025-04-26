package game.TD.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.*;
import game.TD.BuildZoneManager;
import game.TD.components.*;
import game.TD.entities.towers.DroneFactory;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerUpgradeTable;

public class DroneMakerSystem extends IteratingSystem {
    private static final float DRONE_RADIUS = 24f;
    private static final float TOWER_SPACE_RADIUS = 34f;

    private final DroneFactory droneFactory;
    private final DronePlacementSystem dronePlacementSystem;

    public DroneMakerSystem(DroneFactory droneFactory, DronePlacementSystem dronePlacementSystem) {
        super(Family.all(
            DroneMakerComponent.class,
            PositionComponent.class,
            DronePlacementComponent.class,
            TowerComponent.class
        ).get());

        this.droneFactory = droneFactory;
        this.dronePlacementSystem = dronePlacementSystem;
    }

    @Override
    protected void processEntity(Entity tower, float deltaTime) {
        DroneMakerComponent dmc = tower.getComponent(DroneMakerComponent.class);
        PositionComponent pc = tower.getComponent(PositionComponent.class);
        DronePlacementComponent dpc = tower.getComponent(DronePlacementComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        TowerStats stats = TowerUpgradeTable.getStats(towerComp.type, towerComp.level);

        // Initialize timers for all potential drones
        ensureTimersInitialized(dmc);

        // Process each drone slot
        for (int i = 0; i < dmc.maxDrones; i++) {
            processDroneSlot(tower, dmc, pc, dpc, stats, i, deltaTime);
        }
    }

    private void ensureTimersInitialized(DroneMakerComponent dmc) {
        while (dmc.spawnTimers.size < dmc.maxDrones) {
            dmc.spawnTimers.add(dmc.spawnInterval * 0.5f); // Start with half interval
        }
    }

    private void processDroneSlot(Entity tower, DroneMakerComponent dmc, PositionComponent pc,
                                  DronePlacementComponent dpc, TowerStats stats, int slotIndex, float deltaTime) {
        // Skip if this slot already has an active drone
        if (slotIndex < dmc.activeDrones.size && dmc.activeDrones.get(slotIndex) != null) {
            return;
        }

        // Update timer for this drone slot
        float timer = dmc.spawnTimers.get(slotIndex) + deltaTime;
        dmc.spawnTimers.set(slotIndex, timer);

        // Check if ready to spawn
        if (timer >= dmc.spawnInterval) {
            attemptDroneSpawn(tower, dmc, pc, dpc, stats, slotIndex);
        }
    }

    private void attemptDroneSpawn(Entity tower, DroneMakerComponent dmc, PositionComponent pc,
                                   DronePlacementComponent dpc, TowerStats stats, int slotIndex) {
        // Request new placement if needed
        if (!dpc.placementReady) {
            dpc.requestPlacement = true;
            return;
        }

        // Verify the suggested position
        if (dpc.placementReady && dpc.suggestedPosition != null) {
            Vector2 spawnPos = dpc.suggestedPosition;

            // Validate position
            if (!isValidSpawnPosition(spawnPos, pc.center, stats.range, dmc)) {
                dpc.placementReady = false; // Force new placement attempt
                return;
            }

            // Create the drone
            Entity drone = droneFactory.createDrone(tower, spawnPos.x, spawnPos.y);
            getEngine().addEntity(drone);

            // Update tracking
            if (slotIndex < dmc.activeDrones.size) {
                dmc.activeDrones.set(slotIndex, drone);
            } else {
                dmc.activeDrones.add(drone);
            }

            dmc.spawnTimers.set(slotIndex, 0f);
            dpc.placementReady = false;
        }
    }

    private boolean isValidSpawnPosition(Vector2 spawnPos, Vector2 towerPos, float towerRange,
                                         DroneMakerComponent dmc) {
        // Check range
        if (towerPos.dst(spawnPos) > towerRange) {
            return false;
        }

        // Check tower collision
        if (towerPos.dst(spawnPos) < TOWER_SPACE_RADIUS) {
            return false;
        }

        // Check drone collisions
        for (Entity existingDrone : dmc.activeDrones) {
            if (existingDrone != null) {
                PositionComponent existingPos = existingDrone.getComponent(PositionComponent.class);
                if (existingPos != null && existingPos.position.dst(spawnPos) < DRONE_RADIUS * 2) {
                    return false;
                }
            }
        }

        // Final verification of zone overlap
        return !dronePlacementSystem.doesDroneOverlapAnyZone(spawnPos);
    }




}
