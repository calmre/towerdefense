package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.systems.IteratingSystem;
import game.TD.components.PlayerComponent;
import static com.badlogic.ashley.core.Family.all;

public class PlayerSystem extends IteratingSystem {
    public PlayerSystem() {
        super(all(PlayerComponent.class).get());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        PlayerComponent player = entity.getComponent(PlayerComponent.class);
        // Process regen, passive gold income, or game over logic
        if (player.health <= 0) {
            System.out.println("Game Over!");
            // Trigger end screen, etc.
        }
    }
}
