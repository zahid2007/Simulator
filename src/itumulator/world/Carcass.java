package itumulator.world;

import itumulator.simulator.Actor;
import java.util.ArrayList;
import java.util.Random;
import java.awt.Color;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;

public class Carcass implements Actor, NonBlocking,
        DynamicDisplayInformationProvider {

    /* The remaining amount of meat */
    private int meat;

    /* The number of simulation steps since the carcass was created */
    private int age;

    /* The amount of meat before decay or feeding including any meat added later */
    private int originalMeat;

    /* The fungus growing inside the carcass if present */
    private Fungi fungi;

    /**
     * Creates a carcass with the specified amount of meat
     * @param meat the initial amount of meat
     */
    public Carcass(int meat) {
        this.meat = meat;
        originalMeat = meat;
        age = 0;
        fungi = null;
    }

    /**
     * Ages the carcass and updates its decay during one simulation step
     * @param world the world containing the carcass
     */
    @Override
    public void act(World world) {

        /* Ends the turn if the carcass has already been removed */
        if (!world.contains(this)) {
            return;
        }

        age++;

        /* Gives the carcass a one percent chance to grow a fungus */
        if (!hasFungi() && Math.random() < 0.01) {
            addFungi();
        }

        /* Carcasses with fungi decay faster */
        if (hasFungi()) {

            /* Loses one unit of meat every two simulation steps */
            if (age % 2 == 0) {
                meat--;
            }

        } else {

            /* Loses one unit of meat every five simulation steps */
            if (age % 5 == 0) {
                meat--;
            }
        }

        /* Removes the carcass when no meat remains */
        if (meat <= 0) {
            removeCarcass(world);
        }
    }

    /**
     * Places carcasses without fungi on random free tiles
     * @param world the world where the carcasses are placed
     * @param amount the requested number of carcasses
     */
    public static void spawnCarcass(World world, int amount) {

        spawnCarcass(world, amount, false);
    }

    /**
     * Places carcasses on random free tiles with optional fungi
     * @param world the world where the carcasses are placed
     * @param amount the requested number of carcasses
     * @param withFungi whether each carcass should contain a fungus
     */
    public static void spawnCarcass(World world, int amount,
                                    boolean withFungi) {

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

        /* Places carcasses until the requested count is reached or no free tiles remain */
        for (int i = 0; i < amount; i++) {

            if (freeLocations.isEmpty()) {
                return;
            }

            int index = r.nextInt(freeLocations.size());
            Location loc = freeLocations.remove(index);

            Carcass carcass = new Carcass(10);

            /* Adds a fungus when requested by the input */
            if (withFungi) {
                carcass.addFungi();
            }

            world.setTile(loc, carcass);
        }
    }

    /**
     * Adds meat to an existing carcass or places a new carcass at or near the given tile
     * @param world the world where the carcass is placed
     * @param loc the preferred location for the carcass
     * @param meat the amount of meat to add
     */
    public static void addCarcass(World world, Location loc, int meat) {

        /* Checks whether the nonblocking slot on the tile is occupied */
        if (world.containsNonBlocking(loc)) {

            Object object = world.getNonBlocking(loc);

            /* Adds the meat to an existing carcass on the tile */
            if (object instanceof Carcass) {

                Carcass carcass = (Carcass) object;
                carcass.meat += meat;
                carcass.originalMeat += meat;

                return;
            }

            /* Removes grass to make room for the carcass */
            else if (object instanceof Grass) {

                world.delete(object);
            }

            /* Preserves other objects on the tile */
            else {

                /* Looks for a free neighboring tile */
                for (Location field : world.getSurroundingTiles(loc)) {

                    if (world.isTileEmpty(field)
                            && !world.containsNonBlocking(field)) {

                        world.setTile(field, new Carcass(meat));
                        return;
                    }
                }

                /* Looks for a neighboring grass tile if no empty tile is available */
                for (Location field : world.getSurroundingTiles(loc)) {

                    if (world.isTileEmpty(field)
                            && world.containsNonBlocking(field)) {

                        Object neighbour = world.getNonBlocking(field);

                        if (neighbour instanceof Grass) {

                            world.delete(neighbour);
                            world.setTile(field, new Carcass(meat));
                            return;
                        }
                    }
                }

                return;
            }
        }

        /* Places the carcass on the preferred tile */
        world.setTile(loc, new Carcass(meat));
    }

    /**
     * Removes up to the requested amount of meat from the carcass
     * @param world the world containing the carcass
     * @param amount the requested amount of meat
     * @return the amount of meat actually eaten
     */
    public int eatMeat(World world, int amount) {

        /* Rejects invalid amounts and requests to eat a removed carcass */
        if (amount <= 0 || !world.contains(this)) {
            return 0;
        }

        int eaten = amount;

        /* Limits the amount eaten to the meat available */
        if (amount > meat) {
            eaten = meat;
        }

        meat -= eaten;

        /* Removes the carcass when all the meat has been eaten */
        if (meat <= 0) {
            removeCarcass(world);
        }

        return eaten;
    }

    /**
     * Checks whether the carcass contains a fungus for requirement K3-2a
     * @return true if the carcass contains a fungus
     */
    public boolean hasFungi() {

        return fungi != null;
    }

    /**
     * Adds a fungus to the carcass if it has none for requirement K3-2a
     */
    public void addFungi() {

        if (!hasFungi()) {

            /* Uses the carcass size to determine the fungus lifespan */
            fungi = new Fungi(originalMeat);
        }
    }

    /**
     * Removes the carcass and places its fungus on the same tile if present
     * @param world the world containing the carcass
     */
    private void removeCarcass(World world) {

        Location position = world.getLocation(this);

        world.delete(this);

        if (hasFungi()) {

            world.setTile(position, fungi);
        }
    }

    /**
     * Returns the remaining amount of meat
     * @return the remaining amount of meat
     */
    public int getMeat() {
        return meat;
    }

    /**
     * Returns the age of the carcass
     * @return the age in simulation steps
     */
    public int getAge() {
        return age;
    }

    /**
     * Selects the carcass image based on the remaining amount of meat
     * @return the display information for the carcass
     */
    @Override
    public DisplayInformation getInformation() {

        /* Uses the large image when more than five units of meat remain */
        if (meat > 5) {
            return new DisplayInformation(Color.RED, "carcass");
        }

        /* Uses the small image when five or fewer units remain */
        else {
            return new DisplayInformation(Color.RED, "carcass-small");
        }
    }
}