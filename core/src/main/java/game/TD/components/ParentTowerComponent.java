package game.TD.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.Entity;

public class ParentTowerComponent implements Component {
    public Entity parentTower;

    public ParentTowerComponent(Entity parentTower) {
        this.parentTower = parentTower;
    }
}
