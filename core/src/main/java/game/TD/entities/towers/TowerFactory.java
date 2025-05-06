package game.TD.entities.towers;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.targeting.TargetingMode;
import game.TD.utils.SpatialGrid;

import java.awt.*;

import static game.TD.systems.DronePlacementSystem.DRONE_SPACING;

public class TowerFactory {
    private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/towers.atlas"));

    public static Entity createTower(TowerType type, int level, TargetingMode targetingMode, float x, float y) {
        Gdx.app.log("EntityAddDebug", "Trying to add entity: tower");

        Entity tower = new Entity();


        // Get texture region from atlas
        TextureRegion towerRegion = ATLAS.findRegion(type.getTextureName());
        if (towerRegion == null) {
            throw new IllegalArgumentException("Error: Tower texture region not found in atlas for " + type.getTextureName());
        }

        // Create and assign sprite
        Sprite towerSprite = new Sprite(towerRegion);
        towerSprite.setSize(216,216);
        towerSprite.setPosition(x, y);
        towerSprite.setOriginCenter();

        SpriteComponent spriteComp = new SpriteComponent(towerSprite);
        tower.add(spriteComp);
        float halfW = towerSprite.getWidth()/2f;
        float halfH = towerSprite.getHeight()/2f;
        PositionComponent pc = new PositionComponent(x-halfW, y-halfH,spriteComp);
        tower.add(pc);

        TowerComponent towerComp = new TowerComponent(type, level,targetingMode);
        TowerStats stats = towerComp.stats;

        towerComp.fireTimer = stats.getFireRate();
        tower.add(towerComp);

        tower.add(new DirectionComponent(new Vector2(0, 1))); // Default upward
        tower.add(new ShapeComponent(pc.center,stats.range));
        if(towerComp.type == TowerType.DEPLOYER){
            DroneMakerComponent dmc = new DroneMakerComponent(stats.maxDrones);
            dmc.droneGrid = new SpatialGrid(DRONE_SPACING * 1.5f);
            tower.add(dmc);
            DronePlacementComponent dpc = new DronePlacementComponent(stats.range);
            dpc.requestPlacement = true;
            tower.add(dpc);
        }
        if(towerComp.type == TowerType.BUFF) {
        	tower.add(new BuffComponent());

        }
        tower.add(new HighlightComponent(Color.WHITE,1.5f));
        return tower;
    }
}
