package game.TD.entities.enemies;

import com.badlogic.gdx.math.Vector2;
import java.util.Arrays;
import java.util.List;
import game.TD.Main;

import static game.TD.screens.GameplayScreen.WORLD_WIDTH;
import static game.TD.screens.GameplayScreen.WORLD_HEIGHT;

public enum Waypoints {

    PATH_ONE(Arrays.asList(
        new Vector2(10, WORLD_HEIGHT / 2 - 50),
        new Vector2(WORLD_WIDTH - 10, WORLD_HEIGHT / 2 - 50) // Correctly uses the constants
    )),

    PATH_TWO(Arrays.asList(
        new Vector2(50, 600),
        new Vector2(250, 600),
        new Vector2(250, 400),
        new Vector2(450, 400)
    )),

    PATH_CIRCLE(Arrays.asList(
        new Vector2(10, WORLD_HEIGHT / 2 - 50),
        new Vector2(WORLD_WIDTH /2, WORLD_HEIGHT),
        new Vector2(WORLD_WIDTH, WORLD_HEIGHT / 2-50),
        new Vector2(WORLD_WIDTH /2, 10),
        new Vector2(10,WORLD_HEIGHT / 2 - 50)

    ));


    private final List<Vector2> path;

    Waypoints(List<Vector2> path) {
        this.path = path;
    }

    public List<Vector2> getPath() {
        return path;
    }
}
