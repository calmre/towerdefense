package game.TD.entities.projectiles;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.entities.towers.TowerStats;
import game.TD.entities.towers.TowerType;
import game.TD.entities.towers.TowerUpgradeTable;
import game.TD.utils.ShotIDGenerator;

import java.util.ArrayList;
import java.util.List;

public class BulletFactory {

    private static final Texture BULLET_TEXTURE = new Texture("towers/tower_bullet.png");

    public static Entity createBullets(float x, float y, float speed, Vector2 direction, TowerType towerType, int towerLevel, int shotID) {

        TowerStats stats = TowerUpgradeTable.getStats(towerType, towerLevel);
        float maxRange = stats.getRange() * 1.15f;

        // Basic bullet creation – extend this if needed for multi-shot, splash, etc.
        Vector2 normalizedDirection = new Vector2(direction).nor();

        Entity bullet = new Entity();
        bullet.add(new PositionComponent(x, y));
        bullet.add(new VelocityComponent(speed));
        bullet.add(new DirectionComponent(normalizedDirection));
        switch (towerType){
            case BASIC:
                bullet.add(new BulletComponent(new Vector2(x, y), maxRange, stats.getDamage(), stats.getBulletHp(),shotID));
                break;
            case BOMBER:
                bullet.add(new BulletComponent(new Vector2(x, y), maxRange, stats.getBombDamage(), stats.getBombRadius(),stats.getBulletHp(),shotID));

        }

        Sprite sprite = new Sprite(BULLET_TEXTURE);
        sprite.setSize(50, 50); // Adjust size as needed
        sprite.setOriginCenter();
        sprite.setRotation(normalizedDirection.angleDeg() - 90);
        bullet.add(new SpriteComponent(sprite));


        return bullet;
    }
}
