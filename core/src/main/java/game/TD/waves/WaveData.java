package game.TD.waves;

import java.util.List;

public class WaveData {
    public int waveNumber;
    public List<PathGroup> paths; // Each path group spawns independently

    public static class PathGroup {
        public String path; // "path1", "path2", etc.
        public List<EnemySpawn> enemies;
        public float betweenTypes; // Delay between enemy types (if multiple)
    }

    public static class EnemySpawn {
        public String type;
        public int count;
        public float spawnInterval; // Delay between each enemy
    }
}
