package game.TD.targeting;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.math.Vector2;
import game.TD.entities.towers.TowerStats;

public interface TargetingStrategy {
    Entity selectTarget(Vector2 towerPosition, float range, TowerStats stats, ImmutableArray<Entity> enemies);
}
