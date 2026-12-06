import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.Random;
import java.util.Set;

public class Person implements Actor {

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
        // Delete this Person if it is night
        if (world.isNight()) {
            world.delete(this);
            return;
        }

        // Get surrounding tiles
        Location currentTileLoc = world.getLocation(this);
        Set<Location> freeLocations = world.getSurroundingTiles(currentTileLoc);

        // Determine if there are any free locations left
        int size = world.getSize();
        boolean hasFreeLocations = false;
        for (int x = 0; x < size && !hasFreeLocations; x++) {
            for (int y = 0; y < size; y++) {
                if (world.isTileEmpty(new Location(x, y))) {
                    hasFreeLocations = true;
                    break;
                }
            }
        }

        // If no free locations, print error msg
        if (!hasFreeLocations) {
            System.out.println("No free locations");
            return;
        }

        // Default value for new tile location is old tile location, which is of course blocked,
        // and is therefore sure to print an error message if a new and empty tile isn't found
        Location newTileLoc = world.getCurrentLocation(); // new Location(currentTileLoc.getX(), currentTileLoc.getY());

        // Make sure the new location is completely random, and within the bounds (size) of the world
        Random r = new Random();
        int x, y;
        while (!world.isTileEmpty(newTileLoc)) {
            x = r.nextInt(0, size);
            y = r.nextInt(0, size);
            newTileLoc = new Location(x, y);
        }

        world.move(this, newTileLoc);

        /*
        // Make sure we can move by checking that there is at least 1 empty surrounding tile,
        // then choose the first empty tile as the new tile's Location
        if (!freeLocations.isEmpty()) {
            for (Location loc : freeLocations) {
                if (world.isTileEmpty(loc)) {
                    newTileLoc = loc;
                    break;
                }
            }
        }

        // If still not empty, no surrounding tile was found and new location should equal current location
        if (!world.isTileEmpty(newTileLoc)) {
            System.out.printf("Cannot move from tile (%d, %d) to tile (%d, %d);\nall surrounding tiles are blocked.\n",
                    currentTileLoc.getX(), currentTileLoc.getY(),
                    newTileLoc.getX(), newTileLoc.getY());
            return;
        }

        // At this point we must have found an empty tile, so now we move there
        world.move(this, newTileLoc);

        System.out.printf("Current Tile Location: (%d, %d)\n", currentTileLoc.getX(), currentTileLoc.getY());
        System.out.printf("New Tile Location: (%d, %d)\n", newTileLoc.getX(), newTileLoc.getY());

         */
    }
}
