package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.Gdx;
import game.TD.UIManager;
import game.TD.components.*;
import game.TD.event.EnemyDeathEvent;
import game.TD.event.EnemyEndEvent;
import game.TD.event.TowerSellEvent;
import game.TD.waves.WaveManager;

public class PlayerSystem extends IteratingSystem {
    private final UIManager uiManager;
    private final WaveManager waveManager;
    private Engine engine;

    public PlayerSystem(UIManager uiManager, WaveManager waveManager) {
        super(Family.all(PlayerComponent.class).get());
        this.uiManager = uiManager;
        this.waveManager = waveManager;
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

        // Iterate over all players (assuming you have only one player here)
        for (Entity player : getEntities()) {
            PlayerComponent pc = player.getComponent(PlayerComponent.class);
            pc.playerGold += event.goldValue;

            // Update the UI immediately with the new gold value
            uiManager.updatePlayerGold(pc.playerGold);
            uiManager.previewTowerBoxes(pc);

            // Log the result for debugging
            Gdx.app.log("PlayerSystem",
                "Enemy died - gold added: " + event.goldValue +
                    " Total: " + pc.playerGold +" Wave: "+waveManager.getCurrentWave());
        }
    }
    public void onTowerSell(TowerSellEvent event){
        for (Entity player : getEntities()){
            PlayerComponent pc = player.getComponent(PlayerComponent.class);
            pc.playerGold += event.sellAmount;

            uiManager.updatePlayerGold(pc.playerGold);
        }
    }


    public void onEnemyEnd(EnemyEndEvent event){
        for (Entity player : getEntities()){
            PlayerComponent pc = player.getComponent(PlayerComponent.class);
            pc.playerHealth -= event.enemyHp;
            if(pc.playerHealth < 0 ){
                pc.playerHealth = 0;
            }
            uiManager.updatePlayerHealth(pc.playerHealth);
        }
    }
}
