package game.TD.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import game.TD.components.SlownessComponent;
import game.TD.components.VelocityComponent;

public class SlownessSystem extends EntitySystem {
    private ImmutableArray<Entity> entities;

    @Override
    public void addedToEngine(Engine engine) {
        entities = engine.getEntitiesFor(Family.all(SlownessComponent.class, VelocityComponent.class).get());
    }

    @Override
    public void update(float deltaTime) {
        for (Entity e : entities) {
            SlownessComponent slow = e.getComponent(SlownessComponent.class);
            VelocityComponent vel = e.getComponent(VelocityComponent.class);

            // Apply slowed speed
            float originalSpeed = vel.originalSpeed; // You should store this somewhere
            vel.speed = originalSpeed * slow.slowMultiplier;

            slow.timer += deltaTime;
            if (slow.timer >= slow.duration) {
                vel.speed = originalSpeed;
                e.remove(SlownessComponent.class);
            }
        }
    }
}
