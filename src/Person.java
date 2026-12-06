import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;

public class Person implements Actor, NonBlocking {

    /**
     * The method called whenever the actor needs to simulate actions. The worlds 'current location' is only set at the time when the method is called.
     * Thus, if you use setTile, remove, or delete, the current position does not automatically update. This has multiple implications, e.g.,  if you want to use {@link World#getSurroundingTiles}  after
     * using {@link World#setTile} within the act method, the program will throw an exception. This can be circumvented by updating the current location ({@link World#setCurrentLocation}) or
     * exclusively using the World methods  which accepts a location parameter (by the same name).
     *
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        System.out.println("Test");
    }
}
