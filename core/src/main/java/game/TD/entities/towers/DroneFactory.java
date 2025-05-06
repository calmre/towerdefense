package game.TD.entities.towers;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.systems.DronePlacementSystem;

public class DroneFactory {
    private Engine engine;
    private DronePlacementSystem placementSystem;

    public DroneFactory(Engine engine,DronePlacementSystem placementSystem) {
        this.engine = engine;
        this.placementSystem = placementSystem;
    }
        public Entity createDrone(Entity towerEntity, float x, float y) {
            Gdx.app.log("EntityAddDebug", "Trying to add entity: drone");

            Entity drone = new Entity();
            Texture droneTexture = new Texture("towers/torso_01.png");
            Sprite droneSprite = new Sprite(droneTexture);
            droneSprite.setOriginCenter();
            droneSprite.setSize(128,128);
            TowerComponent tc = towerEntity.getComponent(TowerComponent.class);
            TowerStats stats = tc.stats;
            SpriteComponent spriteComp = new SpriteComponent(droneSprite);
            drone.add(spriteComp);
            drone.add(new DirectionComponent(new Vector2(0, 1))); // Default upward
            float centerX = x-droneSprite.getHeight()/2f;
            float centerY = y- droneSprite.getWidth()/2f;
            PositionComponent pc = new PositionComponent(centerX,centerY,spriteComp);
            drone.add(pc);
            DroneComponent dc = new DroneComponent();
            dc.fireTimer = stats.fireRate;
            drone.add(dc); // Just marks it as a drone

            //drone.add(new StationaryComponent()); // No movement
            drone.add(new ParentTowerComponent(towerEntity)); // 👈 Link to spawner
            drone.add(new ShapeComponent(pc.center,stats.range*0.8f));
            placementSystem.addDronePosition(pc.center,towerEntity);

            return drone;
        }
}

