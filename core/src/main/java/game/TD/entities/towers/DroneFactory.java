package game.TD.entities.towers;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;

public class DroneFactory {
    private Engine engine;

    public DroneFactory(Engine engine) {
        this.engine = engine;
    }
        public Entity createDrone(Entity towerEntity, float x, float y) {
            Entity drone = new Entity();
            Texture droneTexture = new Texture("towers/torso_01.png");
            Sprite droneSprite = new Sprite(droneTexture);
            droneSprite.setOriginCenter();
            droneSprite.setSize(128,128);
            TowerComponent tc = towerEntity.getComponent(TowerComponent.class);
            TowerStats stats = TowerUpgradeTable.getStats(tc.type,tc.level);
            SpriteComponent spriteComp = new SpriteComponent(droneSprite);
            drone.add(spriteComp);
            drone.add(new DirectionComponent(new Vector2(0, 1))); // Default upward
            float centerX = x-droneSprite.getHeight()/2f;
            float centerY = y- droneSprite.getWidth()/2f;
            drone.add(new PositionComponent(centerX, centerY,spriteComp));
            drone.add(new DroneComponent(tc,stats)); // Just marks it as a drone
            drone.add(new TimerComponent(stats.timeInterval)); // 30s lifespan
            drone.add(new StationaryComponent()); // No movement
            drone.add(new ParentTowerComponent(towerEntity)); // 👈 Link to spawner

            return drone;
        }
}

