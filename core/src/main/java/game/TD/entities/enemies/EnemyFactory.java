package game.TD.entities.enemies;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.*;
import game.TD.waves.WaveManager;

import java.util.List;

public class EnemyFactory {
    private static final TextureAtlas ATLAS = new TextureAtlas(Gdx.files.internal("atlas/enemy.atlas"));

    public static Entity createEnemy(int wave, EnemyType enemyType, List<Vector2> path) {
        TextureRegion texture = ATLAS.findRegion(enemyType.spriteName);
        //Gdx.app.log("", String.valueOf(wave));
        int bonus = (wave >= 10) ? ((wave - 10) / 10 + 1) : 0;
        float health = enemyType.health + bonus;
        float speed = enemyType.speed;

        Entity enemy = new Entity();

        Sprite sprite = new Sprite(texture);
        sprite.setSize(100, 100);
        sprite.setOriginCenter();

        Vector2 spawnPoint = path.get(0).cpy();
        float offsetX = -sprite.getWidth() / 2f;
        float offsetY = -sprite.getHeight() / 2f;
        Vector2 adjustedSpawn = spawnPoint.cpy().add(offsetX, offsetY);

        SpriteComponent spriteComp = new SpriteComponent(sprite);
        sprite.setPosition(adjustedSpawn.x, adjustedSpawn.y);

        Vector2 direction = new Vector2(path.get(1)).sub(path.get(0)).nor();

        enemy.add(new PositionComponent(adjustedSpawn.x, adjustedSpawn.y, spriteComp));
        enemy.add(spriteComp);
        enemy.add(new DirectionComponent(direction));
        enemy.add(new VelocityComponent(speed));
        enemy.add(new WaypointComponent(path));
        enemy.add(new HealthComponent(health));
        enemy.add(new EnemyComponent(enemyType)); // we'll add this next
        enemy.add(new HitboxComponent(50f));
        Color[] bonusColors = new Color[] {
            Color.CLEAR,            // bonus 0 (no bonus) — no highlight
            Color.GRAY,             // bonus 1
            Color.WHITE,            // bonus 2
            Color.GREEN,            // bonus 3
            Color.BLUE,             // bonus 4
            Color.PURPLE,           // bonus 5
            Color.ORANGE,           // bonus 6
            Color.RED,              // bonus 7
            Color.GOLD,             // bonus 8 (you can define GOLD = new Color(1f, 0.84f, 0f, 1f))
            Color.CYAN,             // bonus 9
            Color.PINK              // bonus 10
        };
        Color highlightColor = bonus < bonusColors.length ? bonusColors[bonus] : Color.PINK; // default to pink if beyond range
        enemy.add(new HighlightComponent(highlightColor,1.5f));

        return enemy;
    }

}
