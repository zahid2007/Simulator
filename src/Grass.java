import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import itumulator.world.Location;

import java.util.ArrayList;
import java.util.Random;

public class Grass implements Actor, NonBlocking {

    private Random r = new Random();

    @Override
    public void act(World world) {

        if (r.nextInt(100) < 5) {
            spread(world);
        }
    }

    private void spread(World world) {

        Location current = world.getLocation(this);

        ArrayList<Location> freeLocations = new ArrayList<>();

        for (Location loc : world.getSurroundingTiles(current)) {
            if (world.isTileEmpty(loc)
                    && !world.containsNonBlocking(loc)) {

                freeLocations.add(loc);
            }
        }

        if (!freeLocations.isEmpty()) {
            int index = r.nextInt(freeLocations.size());

            Location newLocation = freeLocations.get(index);

            world.setTile(newLocation, new Grass());
        }
    }
}