package itumulator.world;

import java.util.ArrayList;
import java.util.Random;

public class Bear extends Animal {

    /* The center of the bear territory */
    private Location territory;

    /* The radius of the bear territory */
    private int radius;

    private Random r = new Random();

    /**
     * Creates a bear with a territory radius of four and forty energy
     * @param territory the center of the bear territory
     */
    public Bear(Location territory) {
        super();
        this.territory = territory;
        radius = 4;
        /* Adds thirty energy to the initial ten */
        gainEnergy(30);
    }

    /**
     * Uses energy and handles hunting feeding and movement for one simulation step
     * @param world the world where the bear acts
     */
    @Override
    public void act(World world) {

        /* Ends the turn if the bear has already been removed */
        if (!world.contains(this)) {
            return;
        }

        /* Uses one unit of energy per simulation step */
        useEnergy(1);

        /* Dies when the bear runs out of energy */
        if (getEnergy() <= 0) {
            die(world);
            return;
        }

        /* Looks for prey on nearby tiles */
        bearHunt(world);

        /* Uses the feeding methods inherited from Animal */
        eatCarcass(world);
        eatBerry(world);

        /* Moves within the territory */
        move(world);
    }

    /**
     * Places bears on random free tiles for requirement K2-4a
     * @param world the world where the bears are placed
     * @param amount the requested number of bears
     */
    public static void spawnBear(World world, int amount) {

        Random r = new Random();
        ArrayList<Location> freeLocations = new ArrayList<>();

        int size = world.getSize();

        /* Collects the tiles where a bear can stand */
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {

                Location loc = new Location(x, y);

                if (world.isTileEmpty(loc)) {
                    freeLocations.add(loc);
                }
            }
        }

        /* Places bears until the requested count is reached or no free tiles remain */
        for (int i = 0; i < amount; i++) {

            if (freeLocations.isEmpty()) {
                return;
            }

            int index = r.nextInt(freeLocations.size());
            Location loc = freeLocations.remove(index);

            Bear bear = new Bear(loc);

            /* Places the bear using the method inherited from Animal */
            bear.spawnAnimal(world, loc);
        }
    }

    /**
     * Places a bear at the specified location if there is room
     * @param world the world where the bear is placed
     * @param loc the starting location and center of the territory
     */
    public static void spawnBear(World world, Location loc) {

        if (world.isTileEmpty(loc)) {
            Bear bear = new Bear(loc);
            bear.spawnAnimal(world, loc);
        }
    }

    /**
     * Hunts one neighboring animal within the territory for requirement K2-4b
     * @param world the world where the bear hunts
     */
    private void bearHunt(World world) {

        Location current = world.getLocation(this);

        /* Checks the neighboring tiles for prey */
        for (Location loc : world.getSurroundingTiles(current)) {

            Object prey = world.getTile(loc);

            /* Checks whether the prey is an animal other than a bear */
            if (prey instanceof Animal
                    && !(prey instanceof Bear)
                    && insideTerritory(loc)) {

                Animal animal = (Animal) prey;

                /* Kills the prey and triggers carcass placement */
                animal.die(world);

                /* Moves to the prey tile if there is room */
                if (world.isTileEmpty(loc)) {
                    world.move(this, loc);
                }

                /* Hunts at most one animal per call */
                return;
            }
        }
    }

    /**
     * Checks whether a tile is inside the territory for requirement K2-5a
     * @param loc the location to check
     * @return true if the tile is within the territory radius
     */
    public boolean insideTerritory(Location loc) {

        /* Uses the distance method inherited from Animal */
        return distance(territory, loc) <= radius;
    }

    /**
     * Moves to the first free neighboring tile with food or picks a random free tile
     * @param world the world where the bear moves
     */
    private void move(World world) {

        Location current = world.getLocation(this);

        ArrayList<Location> freeLocations = new ArrayList<>();

        for (Location loc : world.getSurroundingTiles(current)) {

            if (world.isTileEmpty(loc) && insideTerritory(loc)) {

                /* Checks whether the tile contains food */
                if (world.containsNonBlocking(loc)) {

                    Object food = world.getNonBlocking(loc);

                    /* Moves to the tile if it contains a carcass */
                    if (food instanceof Carcass) {
                        world.move(this, loc);
                        return;
                    }

                    /* Moves to the tile if the bush has berries */
                    if (food instanceof BerryBush) {

                        BerryBush bush = (BerryBush) food;

                        if (bush.hasBerries()) {
                            world.move(this, loc);
                            return;
                        }
                    }
                }

                /* Saves the tile as an option for random movement */
                freeLocations.add(loc);
            }
        }

        /* Picks a random free tile if no food was found */
        if (!freeLocations.isEmpty()) {

            int index = r.nextInt(freeLocations.size());
            Location loc = freeLocations.get(index);

            world.move(this, loc);
        }
    }

    /**
     * Returns the center of the territory
     * @return the center of the territory
     */
    public Location getTerritory() {
        return territory;
    }

    /**
     * Returns the amount of meat the bear leaves on death
     * @return thirty units of meat
     */
    @Override
    protected int getMeatAmount() {
        return 30;
    }
}