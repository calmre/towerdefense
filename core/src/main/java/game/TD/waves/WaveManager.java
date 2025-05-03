package game.TD.waves;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import game.TD.WaypointLoader;
import game.TD.components.EnemyComponent;
import game.TD.entities.enemies.EnemyFactory;
import game.TD.entities.enemies.EnemyType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WaveManager {
    private final Engine engine;
    private final List<WaveData> waves;
    private final TiledMap map;

    private final Map<String, List<Vector2>> cachedPaths = new HashMap<>();

    private int currentWaveIndex = 0;
    private float timeSinceLastSpawn = 0;
    private int enemyIndex = 0;
    private int typeIndex = 0;
    private boolean isSpawning = false;

    public WaveManager(Engine engine, List<WaveData> waves, TiledMap map) {
        this.engine = engine;
        this.waves = waves;
        this.map = map;
    }

    public void startNextWave() {
        if (currentWaveIndex >= waves.size()) return;

        isSpawning = true;
        enemyIndex = 0;
        typeIndex = 0;
        timeSinceLastSpawn = 0;

        System.out.println("Wave " + (currentWaveIndex + 1) + " started!");
    }

    public void update(float delta) {
        if (!isSpawning || currentWaveIndex >= waves.size()) return;

        WaveData wave = waves.get(currentWaveIndex);

        if (typeIndex >= wave.enemies.size()) {
            isSpawning = false;
            currentWaveIndex++;
            return;
        }

        WaveData.EnemySpawn spawnData = wave.enemies.get(typeIndex);
        timeSinceLastSpawn += delta;

        if (enemyIndex < spawnData.count && timeSinceLastSpawn >= spawnData.spawnInterval) {
            spawnEnemy(spawnData);
            enemyIndex++;
            timeSinceLastSpawn = 0;
        }

        if (enemyIndex >= spawnData.count) {
            typeIndex++;
            enemyIndex = 0;
            timeSinceLastSpawn = -wave.betweenTypes;
        }
    }

    private void spawnEnemy(WaveData.EnemySpawn enemySpawn) {
        String pathName = enemySpawn.path;
        // Use cached path if available
        List<Vector2> path = cachedPaths.get(pathName);
        if (path == null) {
            path = WaypointLoader.loadWaypoints(map, pathName);
            if (path.isEmpty()) {
                System.err.println("[WaveManager] Failed to load waypoints for path: " + pathName);
                return;
            }
            cachedPaths.put(pathName, path); // Cache it
        }
        EnemyType type = EnemyType.valueOf(enemySpawn.type.toUpperCase());
        Entity enemy = EnemyFactory.createEnemy(type, path);
        engine.addEntity(enemy);
    }

    public boolean isWaveComplete() {
        return !isSpawning &&
            engine.getEntitiesFor(Family.all(EnemyComponent.class).get()).size() == 0;
    }

    public int getWaveSize(){
        return waves.size();
    }
    public int getCurrentWave(){
        return currentWaveIndex+1;
    }
}
