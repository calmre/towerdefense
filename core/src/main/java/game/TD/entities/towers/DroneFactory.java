package game.TD.entities.towers;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import game.TD.components.HealthComponent;
import game.TD.components.PositionComponent;
import game.TD.components.TimerComponent;
import game.TD.components.VelocityComponent;

public class DroneFactory {
    private Engine engine;

    public DroneFactory(Engine engine) {
        this.engine = engine;
    }

    public Entity createDrone(float x, float y) {
        Entity drone = new Entity();

        drone.add(new PositionComponent(x, y));
        drone.add(new DroneComponent()); // Just marks it as a drone
        drone.add(new HealthComponent(10));
        drone.add(new TimerComponent(30)); // 30s lifespan
        drone.add(new StationaryComponent()); // No movement

        return drone;
    }
}

