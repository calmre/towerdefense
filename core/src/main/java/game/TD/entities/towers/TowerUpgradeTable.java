package game.TD.entities.towers;

import java.util.HashMap;
import java.util.Map;

public class TowerUpgradeTable {
    private static final Map<TowerType, Map<Integer, TowerStats>> upgradeStats = new HashMap<>();

    static {
        // Example: BASIC Tower levels
        Map<Integer, TowerStats> basicLevels = new HashMap<>();
        basicLevels.put(1, new TowerStats(300, 1.25f, 1, 1,1,false));
        basicLevels.put(2, new TowerStats(350, 1.0f, 2, 2,2,true));
        basicLevels.put(3, new TowerStats(400, 0.9f, 2, 2,3,true));
        basicLevels.put(4, new TowerStats(450, 0.7f, 3, 3,4,true));

        upgradeStats.put(TowerType.BASIC, basicLevels);

        Map<Integer, TowerStats> bomberLevels = new HashMap<>();
        bomberLevels.put(1, new TowerStats(200, 2, 2, 75f,1,1));
        bomberLevels.put(2, new TowerStats(250, 1.75f, 2, 100f,1,2));
        upgradeStats.put(TowerType.BOMBER, bomberLevels);
        // Do the same for BOMBER, SNIPER, etc.

        Map<Integer, TowerStats> thumperLevels = new HashMap<>();
        thumperLevels.put(1, new TowerStats(1.5f, 1, 150f));
        upgradeStats.put(TowerType.AOE, thumperLevels);

        Map<Integer, TowerStats> sniperLevels = new HashMap<>();
        sniperLevels.put(1, new TowerStats(1500, 2f, 3,0));
        sniperLevels.put(2, new TowerStats(1500, 1.75f, 5,2));

        upgradeStats.put(TowerType.SNIPER, sniperLevels);

        Map<Integer, TowerStats> laserLevels = new HashMap<>();
        laserLevels.put(1, new TowerStats(300, 1.75f, 5));
        upgradeStats.put(TowerType.LASER, laserLevels);

        Map<Integer, TowerStats> slowLevels = new HashMap<>();
        slowLevels.put(1, new TowerStats(300, 2.0f, 1,1,0,0.4f,0,2));
        slowLevels.put(2, new TowerStats(350, 1.75f, 1,2,20f,0.3f,1,3));
        slowLevels.put(3, new TowerStats(400, 1.5f, 1,3,50f,0.2f,2,4));
        upgradeStats.put(TowerType.SLOW, slowLevels);

        Map<Integer, TowerStats> deployerLevels = new HashMap<>();
        deployerLevels.put(1, new TowerStats(150,1.25f,1,1,1,2));
        deployerLevels.put(2, new TowerStats(200,1.25f,1,1,2,3));

        upgradeStats.put(TowerType.DEPLOYER, deployerLevels);

        Map<Integer, TowerStats> buffLevels = new HashMap<>();
        buffLevels.put(1, new TowerStats(150,0.1f,1,0.1f,false,false));
        buffLevels.put(2, new TowerStats(175,0.15f,2,0.15f,false,true));
        buffLevels.put(3, new TowerStats(175,0.2f,3,0.2f,true,true));
        upgradeStats.put(TowerType.BUFF, buffLevels);



    }

    public static TowerStats getStats(TowerType type, int level) {
        return upgradeStats.get(type).get(level);
    }
}


