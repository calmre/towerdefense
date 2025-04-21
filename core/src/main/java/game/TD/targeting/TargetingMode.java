package game.TD.targeting;

public enum TargetingMode {
    CLOSEST,
    FIRST,
    LAST,
    STRONGEST;

    public TargetingMode next() {
        int nextOrdinal = (this.ordinal() + 1) % values().length;
        return values()[nextOrdinal];
    }
}
