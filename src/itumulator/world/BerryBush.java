package itumulator.world;

import itumulator.simulator.Actor;
import java.util.ArrayList;
import java.util.Random;

public class BerryBush implements Actor, NonBlocking {

    /* Tracks whether the bush has berries */
    private boolean hasBerries;

    /* Counts the simulation steps since the berries were eaten */
    private int regrowthTime;

    /**
     * Creates a bush with berries available
     */
    public BerryBush() {
        hasBerries = true;
        regrowthTime = 0;
    }

    /**
     * Regrows berries after ten simulation steps
     * @param world the world where the bush grows
     */
    @Override
    public void act(World world) {

        if (!hasBerries) {
            regrowthTime++;

            if (regrowthTime >= 10) {
                hasBerries = true;
                regrowthTime = 0;
            }
        }
    }

    /**
     * Checks whether the bush has berries
     * @return true if berries are available
     */
    public boolean hasBerries() {
        return hasBerries;
    }

    /**
     * Removes the berries and resets the regrowth timer
     */
    public void eatBerries() {
        hasBerries = false;
        regrowthTime = 0;
    }

    /**
     * Places berry bushes on random free tiles until the requested count is reached or there is no more room
     * @param world the world where the bushes are placed
     * @param amount the requested number of bushes
     */
    public static void spawnBerryBush(World world, int amount) {

        Random r = new Random();

        ArrayList<Location> freeLocations = new ArrayList<>();

        int size = world.getSize();

        /* Collects tiles with both slots free */
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {

                Location loc = new Location(x, y);

                if (world.isTileEmpty(loc)
                        && !world.containsNonBlocking(loc)) {

                    freeLocations.add(loc);
                }
            }
        }

        /* Chooses a different random tile for each bush */
        for (int i = 0; i < amount; i++) {

            if (freeLocations.isEmpty()) {
                return;
            }

            int index = r.nextInt(freeLocations.size());
            Location loc = freeLocations.remove(index);

            world.setTile(loc, new BerryBush());
        }
    }
}