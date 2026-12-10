package itumulator.world;

public class WolfDen extends Burrow{
    /* true betyder flok A og false betyder flok B */
    private final boolean inPackA;

    public WolfDen(boolean inPackA) {
        this.inPackA = inPackA;
    }

    /* Fortæller hvilken flok hulen tilhører */
    public boolean isInPackA() {
        return inPackA;
    }
}
