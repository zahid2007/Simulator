package itumulator.world;

import itumulator.simulator.Actor;

import java.util.ArrayList;

public abstract class Animal implements Actor {

    private int energy;

    /**
     * Creates an animal with ten units of energy
     */
    public Animal() {
        energy = 10;
    }

    /**
     * Places the offspring on the selected tile if there is room
     * @param world the world where the offspring is placed
     * @param location the selected tile
     * @param offspring the animal to place
     */
    protected void spawnEgg(World world, Location location, Animal offspring) {
        if (world.isTileEmpty(location)) {
            offspring.spawnAnimal(world, location);
        }
    }

    /**
     * Returns the current energy of the animal
     * @return the current energy
     */
    protected int getEnergy() {
        return energy;
    }

    /**
     * Increases the energy of the animal
     * @param amount the amount of energy to add
     */
    protected void gainEnergy(int amount) {
        energy = energy + amount;
    }

    /**
     * Decreases the energy of the animal
     * @param cost the amount of energy to subtract
     */
    protected void useEnergy(int cost) {
        energy = energy - cost;
    }

    /**
     * Gives the animal one unit of energy
     */
    protected void eat() {
        gainEnergy(1);
    }

    /**
     * Eats available berries on the current tile and gains five energy
     * @param world the world where the animal looks for berries
     */
    protected void eatBerry(World world) {

        Location position = world.getLocation(this);

        if (world.containsNonBlocking(position)) {

            Object food = world.getNonBlocking(position);

            if (food instanceof BerryBush) {

                BerryBush bush = (BerryBush) food;

                /* Checks whether the bush has berries */
                if (bush.hasBerries()) {

                    bush.eatBerries();
                    gainEnergy(5);
                }
            }
        }
    }

    /**
     * Eats up to ten units of meat from a carcass on the current tile
     * @param world the world where the animal looks for a carcass
     */
    protected void eatCarcass(World world) {

        Location position = world.getLocation(this);

        if (world.containsNonBlocking(position)) {

            Object food = world.getNonBlocking(position);

            if (food instanceof Carcass) {

                Carcass carcass = (Carcass) food;
                int eaten = carcass.eatMeat(world, 10);

                /* Adds energy equal to the amount of meat eaten */
                gainEnergy(eaten);
            }
        }
    }

    /**
     * Eats grass on the current tile and gains two energy
     * @param world the world where the animal looks for grass
     */
    protected void eatGrass(World world) {

        Location position = world.getLocation(this);

        if (world.containsNonBlocking(position)) {

            Object food = world.getNonBlocking(position);

            if (food instanceof Grass) {

                /* Removes the grass after it is eaten */
                world.delete(food);
                gainEnergy(2);
            }
        }
    }

    /**
     * Places the animal on the selected tile
     * @param world the world where the animal is placed
     * @param location the selected tile
     */
    public void spawnAnimal(World world, Location location) {
        world.setTile(location, this);
    }

    /**
     * Defines the behavior of the animal for one simulation step
     * @param world the world where the animal acts
     */
    @Override
    public abstract void act(World world);

    /**
     * Returns the default amount of meat left by the animal on death
     * @return the default amount of meat
     */
    protected int getMeatAmount() {
        return 10;
    }

    /**
     * Removes the animal from the world and requests a carcass at its position
     * @param world the world where the animal dies
     */
    protected void die(World world) {

        Location position = world.getLocation(this);

        world.delete(this);

        Carcass.addCarcass(world, position, getMeatAmount());
    }

    /**
     * Calculates the distance between two tiles when diagonal steps are allowed
     * @param from the starting tile
     * @param to the destination tile
     * @return the larger of the horizontal and vertical distances
     */
    protected int distance(Location from, Location to) {
        int dx = Math.abs(to.getX() - from.getX());
        int dy = Math.abs(to.getY() - from.getY());
        return Math.max(dx, dy);
    }
}