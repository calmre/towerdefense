package game.TD.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import static game.TD.screens.GameplayScreen.WORLD_HEIGHT;
import static game.TD.screens.GameplayScreen.WORLD_WIDTH;

public class SpatialGrid {
    public final float cellSize;
    public final Array<Vector2>[][] grid;
    public final int gridWidth,gridHeight;
    @SuppressWarnings("unchecked")
    public SpatialGrid(float cellSize) {
        this.cellSize = cellSize *1.5f;
        this.gridWidth = (int) Math.ceil(WORLD_WIDTH / cellSize);
        this.gridHeight = (int) Math.ceil(WORLD_HEIGHT / cellSize);

        this.grid = new Array[gridWidth][gridHeight];

        for (int i = 0; i < gridWidth; i++) {
            for (int j = 0; j < gridHeight; j++) {
                grid[i][j] = new Array<>();
            }
        }
    }
    public void add(Vector2 position) {
        int x = (int)(position.x / cellSize);
        int y = (int)(position.y / cellSize);
        if (x >= 0 && x < gridWidth && y >= 0 && y < gridHeight) {
            grid[x][y].add(position);
        }
    }

    public void remove(Vector2 position) {
        int x = (int)(position.x / cellSize);
        int y = (int)(position.y / cellSize);
        if (x >= 0 && x < gridWidth && y >= 0 && y < gridHeight) {
            grid[x][y].removeValue(position, false);
        }
    }

    public boolean contains(Vector2 position) {
        int x = (int)(position.x / cellSize);
        int y = (int)(position.y / cellSize);
        if (x >= 0 && x < gridWidth && y >= 0 && y < gridHeight) {
            return grid[x][y].contains(position, false); // false for epsilon comparison
        }
        return false;
    }

    // In SpatialGrid.java
    public Array<Vector2> getNearby(Vector2 position) {
        Array<Vector2> nearby = new Array<>();
        int x = (int)(position.x / cellSize);
        int y = (int)(position.y / cellSize);

        // Check 3x3 grid cells around the position
        for (int i = Math.max(0, x-1); i <= Math.min(gridWidth-1, x+1); i++) {
            for (int j = Math.max(0, y-1); j <= Math.min(gridHeight-1, y+1); j++) {
                for (Vector2 pos : grid[i][j]) {
                    // Early skip if not in actual proximity
                    if (pos.dst2(position) > cellSize * cellSize * 2) continue;
                    nearby.add(pos);
                }
            }
        }
        return nearby;
    }

    public void clear() {
        for (Array<Vector2>[] row : grid) {
            for (Array<Vector2> cell : row) {
                cell.clear();
            }
        }
    }

}
