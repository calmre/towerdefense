package game.TD.utils;

public class ShotIDGenerator {
    private static int currentID = 0;

    public static int generateShotID() {
        return currentID++;
    }
}

