package game.TD.entities.towers;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;

public class TowerFactory {
    private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/towers.atlas"));

    public static Entity createTower(TowerType type, int level, float x, float y) {
        Entity tower = new Entity();

        // Get tower stats from upgrade table
        TowerStats stats = TowerUpgradeTable.getStats(type, level);
        if (stats == null) {
            throw new IllegalArgumentException("No stats defined for " + type + " at level " + level);
        }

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

        tower.add(new PositionComponent(x-halfW, y-halfH,spriteComp));

        TowerComponent towerComp = new TowerComponent(type, stats.getRange(), stats.getFireRate(), stats.getDamage(), stats.getBulletHp(), level);
        towerComp.fireTimer = stats.getFireRate();
        tower.add(towerComp);

        tower.add(new DirectionComponent(new Vector2(0, 1))); // Default upward

        System.out.println("Tower created at "+ tower.getComponent(PositionComponent.class).position );
        System.out.println("Tower size at "+ tower.getComponent(SpriteComponent.class).sprite.getHeight()+"x"+tower.getComponent(SpriteComponent.class).sprite.getWidth() );
        System.out.println("Tower sprite at "+ tower.getComponent(SpriteComponent.class).sprite.getOriginX()+", "+tower.getComponent(SpriteComponent.class).sprite.getOriginY() );


        return tower;
    }
}
