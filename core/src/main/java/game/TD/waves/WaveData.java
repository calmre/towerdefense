package game.TD.waves;

import java.util.List;

public class WaveData {
    public int waveNumber;
    public List<EnemySpawn> enemies;
    public float betweenTypes; // Time between different enemy types

    public static class EnemySpawn {
        public String type;          // Enemy type (e.g., "BASIC", "GRUNT")
        public int count;            // Number of enemies to spawn
        public float spawnInterval;  // Delay between spawns
        public String path;          // Path identifier (e.g., "path_one")
    }
}
