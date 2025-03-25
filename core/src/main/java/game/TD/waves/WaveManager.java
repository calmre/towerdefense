package game.TD.waves;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import java.util.List;

public class WaveManager {
    private List<Wave> waves;
    private int currentWaveIndex = -1;
    private float spawnTimer = 0;
    private int enemiesSpawned = 0;

    public WaveManager() {
        loadWaves();
    }

    private void loadWaves() {
        FileHandle file = Gdx.files.internal("waves.json");

        if (!file.exists()) {
            System.out.println("Error: waves.json file not found!");
            return;
        }

        String jsonContent = file.readString();
        System.out.println("Loaded JSON content: " + jsonContent); // Debug print

        Json json = new Json();
        WaveData waveData = json.fromJson(WaveData.class, jsonContent);

        if (waveData == null || waveData.waves == null || waveData.waves.isEmpty()) {
            System.out.println("Error: WaveData is empty or invalid!");
        } else {
            System.out.println("Successfully loaded " + waveData.waves.size() + " waves.");
        }

        waves = waveData.waves; // Load the waves correctly
    }


    public boolean hasMoreWaves() {
        return currentWaveIndex + 1 < waves.size();
    }

    public void startNextWave() {
        if (hasMoreWaves()) {
            currentWaveIndex++;
            enemiesSpawned = 0;
            spawnTimer = 0;
        }
    }

    public Wave getCurrentWave() {
        return (currentWaveIndex >= 0 && currentWaveIndex < waves.size()) ? waves.get(currentWaveIndex) : null;
    }

    public boolean shouldSpawnEnemy(float deltaTime) {
        Wave wave = getCurrentWave();
        if (wave == null) return false;

        spawnTimer += deltaTime;
        if (spawnTimer >= wave.interval && enemiesSpawned < wave.count) {
            spawnTimer = 0;
            enemiesSpawned++;
            return true;
        }
        return false;
    }

    public boolean isWaveComplete() {
        Wave wave = getCurrentWave();
        return wave != null && enemiesSpawned >= wave.count;
    }
}
