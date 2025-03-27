package game.TD.entities.towers;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;

public class TowerFactory {
    private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/towers.atlas"));
    public static Entity createTower(TowerType type, float x, float y) {
        Entity tower = new Entity();
        tower.add(new PositionComponent(x, y));

        TextureRegion towerRegion;
        float range = 0;
        float fireRate = 0;
        int damage = 0;

        // Assign texture, range, fire rate, and damage based on tower type
        switch (type) {
            case BASIC:
                towerRegion = ATLAS.findRegion("row-1-column-1");
                range = 200;
                fireRate = 1.5f;
                damage = 10;
                break;
            case SNIPER:
                towerRegion = ATLAS.findRegion("sniper_tower");
                range = 500;
                fireRate = 3.0f;
                damage = 50;
                break;
            case CANNON:
                towerRegion = ATLAS.findRegion("cannon_tower");
                range = 300;
                fireRate = 2.0f;
                damage = 30;
                break;
            default:
                throw new IllegalArgumentException("Unknown Tower Type!");
        }

        if (towerRegion == null) {
            throw new IllegalArgumentException("Error: Tower texture region not found in atlas!");
        }

        Sprite towerSprite = new Sprite(towerRegion);
        towerSprite.setPosition(x, y);
        tower.add(new SpriteComponent(towerSprite));
        tower.add(new TowerComponent(type, range, fireRate, damage)); // Attach tower stats
        tower.add(new DirectionComponent(new Vector2(0, 1))); // Matches the sprite's actual direction

        return tower;
    }
}
