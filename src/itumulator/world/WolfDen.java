package itumulator.world;

/**
 * Represents a burrow belonging to a wolf pack
 */
public class WolfDen extends Burrow {
    /* True means pack A and false means pack B */
    private final boolean inPackA;

    /**
     * Creates a den for the specified wolf pack
     * @param inPackA true for pack A or false for pack B
     */
    public WolfDen(boolean inPackA) {
        this.inPackA = inPackA;
    }

    /**
     * Checks whether the den belongs to pack A
     * @return true for pack A or false for pack B
     */
    public boolean isInPackA() {
        return inPackA;
    }
}