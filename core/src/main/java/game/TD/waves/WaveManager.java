package game.TD.waves;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import game.TD.MapManager;
import game.TD.UIManager;
import game.TD.components.EnemyComponent;
import game.TD.components.PlayerComponent;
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
    private final Map<String, PathSpawner> activePathSpawners = new HashMap<>();
    private UIManager uiManager; // nullable at first

    private int currentWaveIndex = 0;
    private boolean isSpawning = false;
    private MapManager mapManager;
    private EnemyFactory enemyFactory;

    public WaveManager(Engine engine,EnemyFactory enemyFactory, List<WaveData> waves, TiledMap map) {
        this.engine = engine;
        this.waves = waves;
        this.map = map;
        this.enemyFactory = enemyFactory;
    }

    public void startNextWave() {
        if (!isWaveComplete()) return; // optional sanity check
        if (currentWaveIndex >= waves.size()+1) return;

        WaveData currentWave = waves.get(currentWaveIndex);
        activePathSpawners.clear();

        // Initialize spawners for each path in the wave
        for (WaveData.PathGroup pathGroup : currentWave.paths) {
            PathSpawner spawner = new PathSpawner(pathGroup);
            activePathSpawners.put(pathGroup.path, spawner);
        }

        isSpawning = true;

        currentWaveIndex++;
    }

    public void update(float delta) {

        if (!isSpawning || currentWaveIndex >= waves.size()+1) return;
        //Gdx.app.log("WaveManager", "Update running. Wave " + currentWaveIndex + "/" + waves.size() + " | Spawning: " + isSpawning);
        boolean allPathsComplete = true;

        // Update all active path spawners
        for (PathSpawner spawner : activePathSpawners.values()) {
            spawner.update(delta);

            if (!spawner.isComplete()) {
                allPathsComplete = false;
            }
        }

        // Check if wave is complete
        if (allPathsComplete) {
            isSpawning = false;
            activePathSpawners.clear();
            rewardWaveCompletion(currentWaveIndex-1);
        }

    }

    private void spawnEnemy(String enemyType, String pathName) {
        List<Vector2> path = cachedPaths.get(pathName);
        if (path == null) {
            path = WaypointLoader.loadWaypoints(map, pathName);
            if (path.isEmpty()) {
                System.err.println("[WaveManager] Failed to load waypoints for path: " + pathName);
                return;
            }
            cachedPaths.put(pathName, path);
        }

        EnemyType type = EnemyType.valueOf(enemyType.toUpperCase());
        Entity enemy = enemyFactory.obtainEnemy(currentWaveIndex, type, path);
        if (!engine.getEntities().contains(enemy, true)) {
            engine.addEntity(enemy);
        } else {
            Gdx.app.error("WaveManager", "Enemy already registered: " + enemy);
            throw new IllegalStateException("Duplicate enemy add!");
        }
    }

    private void rewardWaveCompletion(int waveIndex) {
        int baseGold = 100; // Starting bonus for wave 1
        float scalingFactor = 5.5f; // Slightly less aggressive than 6f
        int gold;

        if (waveIndex <= 30) {
            gold = (int)(baseGold + scalingFactor * waveIndex * waveIndex);
        } else {
            // Calculate wave 30's gold first
            int wave30Gold = (int)(baseGold + scalingFactor * 30 * 30);
            // Add a linear increase for each wave beyond 30 (say +500 per wave as an example)
            gold = wave30Gold + (waveIndex - 30) * 500;
        }

        for (Entity player : engine.getEntitiesFor(Family.all(PlayerComponent.class).get())) {
            PlayerComponent pc = player.getComponent(PlayerComponent.class);
            pc.playerGold += gold;
            uiManager.updatePlayerGold(pc.playerGold);
        }
    }



    public boolean isWaveComplete() {
        return !isSpawning &&
            engine.getEntitiesFor(Family.all(EnemyComponent.class).get()).size() == 0;
    }

    public int getWaveSize() {
        return waves.size();
    }

    public int getCurrentWave() {
        return currentWaveIndex;
    }


    public void setUIManager(UIManager uiManager) {
        this.uiManager = uiManager;
    }

    private class PathSpawner {
        private final WaveData.PathGroup pathGroup;
        private float timeSinceLastSpawn = 0;
        private int enemyIndex = 0;
        private int typeIndex = 0;

        public PathSpawner(WaveData.PathGroup pathGroup) {
            this.pathGroup = pathGroup;
        }
        public void update(float delta) {
           // Gdx.app.log("PathSpawner", "TypeIndex: " + typeIndex + " | EnemyIndex: " + enemyIndex + " / " + (pathGroup.enemies.size() > 0 ? pathGroup.enemies.get(typeIndex).count : "none"));


            if (typeIndex >= pathGroup.enemies.size()) {
                return; // This path is complete
            }


            WaveData.EnemySpawn spawnData = pathGroup.enemies.get(typeIndex);
            timeSinceLastSpawn += delta;

            if (enemyIndex < spawnData.count && timeSinceLastSpawn >= spawnData.spawnInterval) {
                spawnEnemy(spawnData.type, pathGroup.path);
                enemyIndex++;
                timeSinceLastSpawn = 0;
            }

            if (enemyIndex >= spawnData.count) {
                typeIndex++;
                enemyIndex = 0;
                timeSinceLastSpawn = -pathGroup.betweenTypes;
            }
        }

        public boolean isComplete() {
            return typeIndex >= pathGroup.enemies.size();
        }
    }
}
