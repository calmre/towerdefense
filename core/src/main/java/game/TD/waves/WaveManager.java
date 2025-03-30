package game.TD.waves;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.math.Vector2;
import game.TD.components.EnemyComponent;
import game.TD.entities.enemies.EnemyFactory;
import game.TD.entities.enemies.Waypoints;

import java.util.List;

public class WaveManager {
    private final Engine engine;
    private final List<WaveData> waves;
    private int currentWaveIndex = 0;
    private float timeSinceLastSpawn = 0;
    private int enemyIndex = 0;
    private int typeIndex = 0;
    private boolean isSpawning = false;

    public WaveManager(Engine engine, List<WaveData> waves) {
        this.engine = engine;
        this.waves = waves;
    }

    public void startNextWave() {
        if (currentWaveIndex >= waves.size()) return; // No more waves

        isSpawning = true;
        enemyIndex = 0;
        typeIndex = 0;
        timeSinceLastSpawn = 0;

        System.out.println("Wave " + (currentWaveIndex + 1) + " started!");
    }

    public void update(float delta) {
        if (!isSpawning) return;

        WaveData wave = waves.get(currentWaveIndex);

        // If all enemy types in the wave are spawned, finish the wave
        if (typeIndex >= wave.enemies.size()) {
            isSpawning = false;
            currentWaveIndex++; // Move to the next wave
            return;
        }

        WaveData.EnemySpawn spawnData = wave.enemies.get(typeIndex);
        timeSinceLastSpawn += delta;

        if (enemyIndex < spawnData.count && timeSinceLastSpawn >= spawnData.spawnInterval) {
            spawnEnemy(spawnData);
            enemyIndex++;
            timeSinceLastSpawn = 0;
        }

        // Move to the next enemy type after finishing spawning all of them
        if (enemyIndex >= spawnData.count) {
            typeIndex++;
            enemyIndex = 0;
            timeSinceLastSpawn = -wave.betweenTypes; // Add delay before next enemy type
        }
    }

    private void spawnEnemy(WaveData.EnemySpawn enemySpawn) {
        try {
            List<Vector2> path = Waypoints.valueOf(enemySpawn.path.toUpperCase()).getPath();
            Entity enemy = EnemyFactory.createEnemy(enemySpawn.type, path);
            engine.addEntity(enemy);

        } catch (IllegalArgumentException e) {
            System.err.println("Invalid path: " + enemySpawn.path);
        }
    }

    public boolean isWaveComplete() {
        return engine.getEntitiesFor(Family.all(EnemyComponent.class).get()).size() == 0 && !isSpawning;
    }
}
