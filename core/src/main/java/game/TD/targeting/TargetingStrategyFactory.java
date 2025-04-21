package game.TD.targeting;

public class TargetingStrategyFactory {

    public static TargetingStrategy getStrategy(TargetingMode mode) {
        switch (mode) {
            case CLOSEST:
                return new ClosestTargetingStrategy();
            case FIRST:
                return new FirstInLineTargetingStrategy();
            case LAST:
                return new LastInLineTargetingStrategy();
            case STRONGEST:
                return new StrongestFirstTargetingStrategy(); // implement or replace with strategy
            default:
                throw new IllegalArgumentException("Unknown targeting mode: " + mode);
        }
    }
}



