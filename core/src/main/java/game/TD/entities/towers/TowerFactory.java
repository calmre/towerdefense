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
        towerSprite.setPosition(x, y);
        towerSprite.setOriginCenter();

        SpriteComponent spriteComp = new SpriteComponent(towerSprite);
        tower.add(spriteComp);

        tower.add(new PositionComponent(x, y,spriteComp));

        if (!(type == TowerType.AOE)){
            tower.add(new TowerComponent(type, stats.getRange(), stats.getFireRate(), stats.getDamage(), stats.getBulletHp(), level));
        }else{
            tower.add(new TowerComponent(type, stats.getBombRadius(),stats.getBombDamage(), stats.getFireRate(),level));
        }
        tower.add(new DirectionComponent(new Vector2(0, 1))); // Default upward

        return tower;
    }
}
