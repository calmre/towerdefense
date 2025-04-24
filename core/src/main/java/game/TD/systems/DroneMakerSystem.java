package game.TD.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.towers.DroneFactory;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerUpgradeTable;

public class DroneMakerSystem extends IteratingSystem {
    private DroneFactory droneFactory;
    private DronePlacementSystem dronePlacementSystem;

    public DroneMakerSystem(DroneFactory droneFactory, DronePlacementSystem dronePlacementSystem) {
        super(Family.all(DroneMakerComponent.class, PositionComponent.class,DronePlacementComponent.class,TowerComponent.class).get());
        this.droneFactory = droneFactory;
        this.dronePlacementSystem = dronePlacementSystem;
    }

    @Override
    protected void processEntity(Entity tower, float deltaTime) {
        DroneMakerComponent dmc = tower.getComponent(DroneMakerComponent.class);
        PositionComponent pc = tower.getComponent(PositionComponent.class);
        DronePlacementComponent dpc = tower.getComponent(DronePlacementComponent.class);
        TowerComponent towerComp = tower.getComponent(TowerComponent.class);
        // Wait for the DronePlacementSystem to finish processing placement before proceeding
         System.out.println(dpc.requestPlacement);
         //System.out.println(dpc.suggestedPosition != null);

        if (dpc.requestPlacement && dpc.suggestedPosition != null) {

            Vector2 spawnPos = dpc.suggestedPosition;
            TowerStats stats = TowerUpgradeTable.getStats(towerComp.type, towerComp.level);

            // Ensure we have enough spawnTimers for maxDrones
            while (dmc.spawnTimers.size < dmc.maxDrones) {
                dmc.spawnTimers.add(0f); // Initialize timers for all drones
            }

            // Check each drone and spawn if its time has come
            for (int i = 0; i < dmc.maxDrones; i++) {
                if (i >= dmc.activeDrones.size || dmc.activeDrones.get(i) == null) {
                    // Update timer for each drone
                    float timer = dmc.spawnTimers.get(i);
                    timer += deltaTime;

                    if (timer >= dmc.spawnInterval) {
                        // Ensure the spawn position is within the tower's range
                        if (pc.center.dst(spawnPos) > stats.range) {
                            continue; // Skip if the spawn position is out of range
                        }

                        // Check for overlap with tower's radius (34f)
                        if (isWithinTowerRadius(spawnPos, pc.center, 34f)) {
                            continue; // Skip this spawn attempt and retry
                        }

                        // Check for overlap with existing drones
                        if (!isOverlap(spawnPos, dmc)) {
                            // Spawn the drone at the best position
                            Entity drone = droneFactory.createDrone(tower, spawnPos.x, spawnPos.y);
                            // Add a circle for visualization (optional)
                            Entity circleEntity = new Entity();
                            circleEntity.add(new CircleComponent(spawnPos, 24f));
                            getEngine().addEntity(circleEntity);

                            if (i < dmc.activeDrones.size) {
                                dmc.activeDrones.set(i, drone); // Update existing drone slot
                            } else {
                                dmc.activeDrones.add(drone); // Add new drone to the list
                            }

                            dmc.spawnTimers.set(i, 0f); // Reset timer for the drone
                            getEngine().addEntity(drone); // Add the drone to the engine
                            dpc.placementReady = false; // ✅ Done with this placement

                        }
                    } else {
                        dmc.spawnTimers.set(i, timer); // Keep the current timer
                    }
                }
            }
        }
    }

    // Check if the drone spawn position is within the tower's radius
    private boolean isWithinTowerRadius(Vector2 dronePos, Vector2 towerPos, float towerSpace) {
        float distance = dronePos.dst(towerPos); // Distance between tower and drone spawn position
        return distance < towerSpace; // Return true if the drone is within the tower's radius
    }

    // Check for overlap with existing drones
    private boolean isOverlap(Vector2 newPos, DroneMakerComponent dmc) {
        for (Entity existingDrone : dmc.activeDrones) {
            PositionComponent existingPos = existingDrone.getComponent(PositionComponent.class);
            float distance = newPos.dst(existingPos.position);
            float droneRadius = 24f; // Assuming a radius for drones (you can adjust this value)
            if (distance < droneRadius) { // If distance between drones is too small
                return true; // Overlap
            }
        }
        return false;
    }
}
