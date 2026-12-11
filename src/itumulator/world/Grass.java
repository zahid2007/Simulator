package itumulator.world;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Random;

import itumulator.simulator.Actor;
import itumulator.executable.Program;
import itumulator.executable.DisplayInformation;

public class Grass implements Actor, NonBlocking {

    private Random r = new Random();

    /**
     * Plants the requested amount of grass on random free tiles
     * @param p the program containing the world and display settings
     * @param amount the number of grass objects to plant
     * @throws IllegalArgumentException if there are too few free tiles
     */
    public static void grassPlant(Program p, int amount) {

        World world = p.getWorld();
        int size = world.getSize();
        Random r = new Random();

        ArrayList<Location> freeLocations = new ArrayList<>();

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

        /* Checks that there is room before planting any grass */
        if (amount > freeLocations.size()) {
            throw new IllegalArgumentException(
                    "Not enough space for grass");
        }

        for (int i = 0; i < amount; i++) {

            int index = r.nextInt(freeLocations.size());

            /* Removes the selected tile so it cannot be picked again */
            Location loc = freeLocations.remove(index);

            world.setTile(loc, new Grass());
        }

        /* Registers the appearance of grass in the simulation */
        p.setDisplayInformation(Grass.class,
                new DisplayInformation(Color.green, "grass"));
    }

    /**
     * Attempts to spread grass with a five percent chance per simulation step
     * @param world the world where the grass grows
     */
    @Override
    public void act(World world) {

        if (r.nextInt(100) < 5) {
            spread(world);
        }
    }

    /**
     * Plants new grass on a random free neighboring tile if one is available
     * @param world the world where the grass spreads
     */
    private void spread(World world) {

        Location current = world.getLocation(this);

        ArrayList<Location> freeLocations = new ArrayList<>();

        /* Collects neighboring tiles with both slots free */
        for (Location loc : world.getSurroundingTiles(current)) {

            if (world.isTileEmpty(loc)
                    && !world.containsNonBlocking(loc)) {

                freeLocations.add(loc);
            }
        }

        if (!freeLocations.isEmpty()) {

            /* Picks a random tile from the available neighbors */
            int index = r.nextInt(freeLocations.size());

            Location newLocation = freeLocations.get(index);

            world.setTile(newLocation, new Grass());
        }
    }
}