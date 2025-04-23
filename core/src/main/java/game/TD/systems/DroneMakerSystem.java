package game.TD.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import game.TD.components.DroneMakerComponent;
import game.TD.components.PositionComponent;
import game.TD.entities.towers.DroneFactory;

public class DroneMakerSystem extends IteratingSystem {
    private Engine engine;
    private DroneFactory droneFactory;

    public DroneMakerSystem(DroneFactory droneFactory) {
        super(Family.all(DroneMakerComponent.class, PositionComponent.class).get());
        this.droneFactory = droneFactory;
    }

    @Override
    protected void processEntity(Entity tower, float deltaTime) {
        DroneMakerComponent dmc = tower.getComponent(DroneMakerComponent.class);
        PositionComponent pc = tower.getComponent(PositionComponent.class);

        dmc.timeSinceLastSpawn += deltaTime;

        if (dmc.timeSinceLastSpawn >= dmc.spawnInterval && dmc.activeDrones.size < dmc.maxDrones) {
            dmc.timeSinceLastSpawn = 0;

            // Spawn drone
            Entity drone = droneFactory.createDrone(pc.position.x, pc.position.y);
            dmc.activeDrones.add(drone);
            getEngine().addEntity(drone); // don't forget to add it!
        }
    }
}

