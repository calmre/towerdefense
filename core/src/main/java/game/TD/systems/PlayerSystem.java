package game.TD.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import game.TD.components.*;
import game.TD.entities.enemies.EnemyType;

import static com.badlogic.ashley.core.Family.all;

public class PlayerSystem extends IteratingSystem {

    private ImmutableArray<Entity> enemies;


    public PlayerSystem() {
        super(all(PlayerComponent.class).get());

    }

    @Override
    public void addedToEngine(Engine engine) {
        enemies = engine.getEntitiesFor(Family.all(EnemyComponent.class).get());
    }


    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        PlayerComponent player = entity.getComponent(PlayerComponent.class);
        // Process regen, passive gold income, or game over logic
        if (player.playerHealth <= 0) {
            System.out.println("Game Over!");
        }

        for(Entity enemy : enemies){
            EnemyComponent ec = enemy.getComponent(EnemyComponent.class);
            HealthComponent hc = enemy.getComponent(HealthComponent.class);
            int gold = ec.type.gold;
            if(hc.isDead){
                player.playerGold += gold;
            }
            Gdx.app.log("Gold gained ", String.valueOf(player.playerGold));
        }
    }
}
