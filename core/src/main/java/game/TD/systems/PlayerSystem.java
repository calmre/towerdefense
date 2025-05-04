package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import game.TD.UIManager;
import game.TD.components.*;
import game.TD.event.EnemyDeathEvent;
import game.TD.event.EnemyEndEvent;

public class PlayerSystem extends IteratingSystem {
    private final UIManager uiManager;
    private Engine engine;

    public PlayerSystem(UIManager uiManager) {
        super(Family.all(PlayerComponent.class).get());
        this.uiManager = uiManager;
    }

    @Override
    public void addedToEngine(Engine engine) {
        super.addedToEngine(engine);
        this.engine = engine;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        PlayerComponent player = entity.getComponent(PlayerComponent.class);

        // Game over check
        if (player.playerHealth <= 0) {
            Gdx.app.log("PlayerSystem", "Game Over!");
            return;
        }
    }

    public void onEnemyDeath(EnemyDeathEvent event) {
        for (Entity player : getEntities()) {
            PlayerComponent pc = player.getComponent(PlayerComponent.class);
            pc.playerGold += event.goldValue;

            // Update UI immediately
            uiManager.updatePlayerGold(pc.playerGold);

            Gdx.app.log("PlayerSystem",
                "Enemy died - gold added: " + event.goldValue +
                    " Total: " + pc.playerGold);
        }
    }

    public void onEnemyEnd(EnemyEndEvent event){
        for (Entity player : getEntities()){
            PlayerComponent pc = player.getComponent(PlayerComponent.class);
            pc.playerHealth -= event.enemyHp;

            uiManager.updatePlayerHealth(pc.playerHealth);
        }
    }
}
