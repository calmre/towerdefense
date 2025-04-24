package game.TD.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.MathUtils;
import game.TD.components.DroneMakerComponent;
import game.TD.components.PositionComponent;
import game.TD.components.TowerComponent;
import game.TD.entities.towers.DroneFactory;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerUpgradeTable;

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
        TowerComponent tc = tower.getComponent(TowerComponent.class);
        TowerStats stats = TowerUpgradeTable.getStats(tc.type,tc.level);

        dmc.timeSinceLastSpawn += deltaTime;

        float radius = stats.range;
        float angle = MathUtils.random(0f, MathUtils.PI2); // Full circle in radians
        float offsetX = MathUtils.cos(angle) * radius;
        float offsetY = MathUtils.sin(angle) * radius;

        float spawnX = pc.position.x + offsetX;
        float spawnY = pc.position.y + offsetY;


        if (dmc.timeSinceLastSpawn >= dmc.spawnInterval && dmc.activeDrones.size < dmc.maxDrones) {
            dmc.timeSinceLastSpawn = 0;
            // Spawn drone
            Entity drone = droneFactory.createDrone(tower,spawnX, spawnY);
            System.out.println("drone spawned at " + spawnX +" "+ spawnY);
            dmc.activeDrones.add(drone);
            getEngine().addEntity(drone); // don't forget to add it!
        }


    }
}

