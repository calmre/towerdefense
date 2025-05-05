package game.TD.entities.towers;

import java.util.HashMap;
import java.util.Map;

public class TowerUpgradeTable {
    private static final Map<TowerType, Map<Integer, TowerStats>> upgradeStats = new HashMap<>();

    static {
        // Example: BASIC Tower levels
        Map<Integer, TowerStats> basicLevels = new HashMap<>();
        basicLevels.put(1, new TowerStats(450,300, 1.25f, 1, 2,1,false));
        basicLevels.put(2, new TowerStats(1125,325, 1.0f, 2, 3,2,true));
        basicLevels.put(3, new TowerStats(3000,350, 0.75f, 4, 4,3,true));
        basicLevels.put(4, new TowerStats(21900,400, 0.5f, 6, 5,4,true));

        upgradeStats.put(TowerType.BASIC, basicLevels);

        Map<Integer, TowerStats> bomberLevels = new HashMap<>();
        bomberLevels.put(1, new TowerStats(550, 200, 2, 2, 75f,1,1));
        bomberLevels.put(2, new TowerStats(1375,250, 1.75f, 4, 100f,1,2));
        bomberLevels.put(3, new TowerStats(3500,275, 1.5f, 6, 115f,1,3));
        bomberLevels.put(4, new TowerStats(22100,300, 1f, 8, 125f,1,4));
        upgradeStats.put(TowerType.BOMBER, bomberLevels);

        Map<Integer, TowerStats> thumperLevels = new HashMap<>();
        thumperLevels.put(1, new TowerStats(500,1.5f, 1, 150f));
        thumperLevels.put(2, new TowerStats(2150,1.0f, 3, 155f));
        thumperLevels.put(3, new TowerStats(6100,0.6f, 5, 160f));
        thumperLevels.put(4, new TowerStats(25200,0.3f, 7, 165f));

        upgradeStats.put(TowerType.AOE, thumperLevels);

        Map<Integer, TowerStats> sniperLevels = new HashMap<>();
        sniperLevels.put(1, new TowerStats(500,2000, 2f, 4,0));
        sniperLevels.put(2, new TowerStats(2200,2000, 1.75f, 7, 2));
        sniperLevels.put(3, new TowerStats(5600,2000, 1.5f, 10, 4));
        sniperLevels.put(4, new TowerStats(24000,2000, 1.3f, 18, 6));

        upgradeStats.put(TowerType.SNIPER, sniperLevels);

        Map<Integer, TowerStats> laserLevels = new HashMap<>();
        laserLevels.put(1, new TowerStats(700,400, 1.75f, 1));
        laserLevels.put(2, new TowerStats(1500,420, 1.5f, 3));
        laserLevels.put(3, new TowerStats(5000,480, 0.9f, 4));
        laserLevels.put(4, new TowerStats(21000,520, 0.6f, 6));

        upgradeStats.put(TowerType.LASER, laserLevels);

        Map<Integer, TowerStats> slowLevels = new HashMap<>();
        slowLevels.put(1, new TowerStats(450,275, 2.0f, 1,1,30f,0.6f,0,0,2));
        slowLevels.put(2, new TowerStats(1100,300, 1.5f, 1,2,30f,0.5f,1,1f,3));
        slowLevels.put(3, new TowerStats(4500,350, 1.0f, 1,3,50f,0.4f,2,0.7f,5));
        slowLevels.put(4, new TowerStats(25000,400, 0.7f, 1,4,70f,0.3f,3,0.5f,6));
        upgradeStats.put(TowerType.SLOW, slowLevels);

        Map<Integer, TowerStats> deployerLevels = new HashMap<>();
        deployerLevels.put(1, new TowerStats(900,150,1.5f,1,1,1,2));
        deployerLevels.put(2, new TowerStats(2500,200,1.25f,2,2,2,3));
        deployerLevels.put(3, new TowerStats(8750,200,0.9f,2,3,2,5));
        deployerLevels.put(4, new TowerStats(29900,200,0.7f,3,5,3,6));


        upgradeStats.put(TowerType.DEPLOYER, deployerLevels);

        Map<Integer, TowerStats> buffLevels = new HashMap<>();
        buffLevels.put(1, new TowerStats(1200,150,0.1f,1,0.1f,false,false));
        buffLevels.put(2, new TowerStats(3000,175,0.15f,2,0.2f,false,true));
        buffLevels.put(3, new TowerStats(10500,175,0.2f,3,0.3f,true,true));
        buffLevels.put(4, new TowerStats(30100,190,0.25f,5,0.4f,true,true));
        upgradeStats.put(TowerType.BUFF, buffLevels);


    }

    public static TowerStats getStats(TowerType type, int level) {
        return upgradeStats.get(type).get(level);
    }
}


