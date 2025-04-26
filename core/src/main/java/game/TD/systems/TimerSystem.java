package game.TD.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import game.TD.components.*;

public class TimerSystem extends IteratingSystem {

    public TimerSystem() {
        super(Family.all(TimerComponent.class).get());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        TimerComponent timer = entity.getComponent(TimerComponent.class);

        if (!timer.isActive) return;

        timer.remainingTime -= deltaTime;

        if (timer.remainingTime <= 0f) {
            // Check if it's a drone
            if (entity.getComponent(DroneComponent.class) != null) {
                ParentTowerComponent ptc = entity.getComponent(ParentTowerComponent.class);
                if (ptc != null) {
                    DroneMakerComponent maker = ptc.parentTower.getComponent(DroneMakerComponent.class);
                    if (maker != null) {
                        maker.activeDrones.removeValue(entity, true);
                    }
                }
            }

            // Remove the expired entity
            getEngine().removeEntity(entity);
        }
    }
}
