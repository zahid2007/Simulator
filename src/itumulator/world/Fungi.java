package itumulator.world;

import itumulator.simulator.Actor;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import java.awt.Color;

public class Fungi implements Actor, NonBlocking,
        DynamicDisplayInformationProvider {

    /* The remaining lifetime in simulation steps */
    private int lifetime;

    /* The maximum distance for spore spread */
    private int radius = 3;

    /**
     * Creates a fungus with a lifetime of two simulation steps per unit of carcass size
     * @param carcassSize the size of the carcass where the fungus forms
     */
    public Fungi(int carcassSize) {

        lifetime = carcassSize * 2;
    }

    /**
     * Attempts to spread spores and reduces the remaining lifetime by one step
     * @param world the world containing the fungus
     */
    @Override
    public void act(World world) {

        /* Ends the turn if the fungus has already been removed */
        if (!world.contains(this)) {
            return;
        }

        spread(world, world.getLocation(this));

        lifetime--;

        /* Removes the fungus when its lifetime expires */
        if (lifetime <= 0) {
            die(world);
        }
    }

    /**
     * Attempts to spread spores to nearby carcasses for requirement K3-2b
     * @param world the world where the fungus searches for carcasses
     * @param position the tile from which the spores spread
     */
    public void spread(World world, Location position) {

        for (Location loc :
                world.getSurroundingTiles(position, radius)) {

            if (world.containsNonBlocking(loc)) {

                Object object = world.getNonBlocking(loc);

                if (object instanceof Carcass) {

                    Carcass carcass = (Carcass) object;

                    /* Checks whether the carcass can host a fungus */
                    if (!carcass.hasFungi()) {

                        /* Gives each eligible carcass a ten percent chance of receiving a fungus */
                        if (Math.random() < 0.1) {
                            carcass.addFungi();
                        }
                    }
                }
            }
        }
    }

    /**
     * Removes the fungus and places grass on its tile if there is room
     * @param world the world where the fungus dies
     */
    private void die(World world) {

        Location position = world.getLocation(this);

        world.delete(this);

        /* Grows grass after the fungus dies for requirement KF3-1a */
        if (!world.containsNonBlocking(position)) {
            world.setTile(position, new Grass());
        }
    }

    /**
     * Returns the remaining lifetime of the fungus
     * @return the remaining lifetime in simulation steps
     */
    public int getLifetime() {
        return lifetime;
    }

    /**
     * Selects the fungus image based on its remaining lifetime
     * @return the display information for the fungus
     */
    @Override
    public DisplayInformation getInformation() {

        if (lifetime > 5) {
            return new DisplayInformation(Color.GRAY, "fungi");
        }

        return new DisplayInformation(Color.GRAY, "fungi-small");
    }
}