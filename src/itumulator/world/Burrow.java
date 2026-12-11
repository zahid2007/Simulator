package itumulator.world;

import itumulator.simulator.Actor;
import java.util.ArrayList;
import java.util.Random;

/**
 * Represents a burrow that can be shared by animals
 * Implements NonBlocking so an animal can stand on the burrow for requirement K1-3b
 */
public class Burrow implements Actor, NonBlocking {

    /* The animals assigned to this burrow */
    private ArrayList<Animal> animals;

    /**
     * Creates a burrow with an empty list of animals
     */
    public Burrow() {
        animals = new ArrayList<>();
    }

    /**
     * Leaves the burrow unchanged during a simulation step
     * @param world the world containing the burrow
     */
    @Override
    public void act(World world) {

    }

    /**
     * Places burrows on random free tiles for requirement K1-3a
     * @param world the world where the burrows are placed
     * @param amount the requested number of burrows
     */
    public static void spawnBurrow(World world, int amount) {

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

        /* Places burrows until the requested count is reached or no free tiles remain */
        for (int i = 0; i < amount; i++) {

            if (freeLocations.isEmpty()) {
                return;
            }

            int index = r.nextInt(freeLocations.size());

            /* Removes the selected tile so it cannot be picked again */
            Location loc = freeLocations.remove(index);

            world.setTile(loc, new Burrow());
        }
    }

    /**
     * Assigns an animal to the burrow once for requirement K1-2f
     * @param animal the animal to assign to the burrow
     */
    public void addAnimal(Animal animal) {
        if (!animals.contains(animal)) {
            animals.add(animal);
        }
    }

    /**
     * Removes an animal from the list of animals assigned to the burrow
     * @param animal the animal to remove
     */
    public void removeAnimal(Animal animal) {
        animals.remove(animal);
    }

    /**
     * Checks whether an animal is assigned to the burrow
     * @param animal the animal to look for
     * @return true if the animal is assigned to the burrow
     */
    public boolean containsAnimal(Animal animal) {
        return animals.contains(animal);
    }

    /**
     * Counts the animals assigned to the burrow
     * @return the number of animals assigned to the burrow
     */
    public int getAmountOfAnimals() {
        return animals.size();
    }
}