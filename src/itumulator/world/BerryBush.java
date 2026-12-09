package itumulator.world;

import itumulator.simulator.Actor;
import java.util.ArrayList;
import java.util.Random;

public class BerryBush implements Actor, NonBlocking {

    // Fortæller om busken har bær
    private boolean hasBerries;

    // Tæller tiden siden bærrene blev spist
    private int regrowthTime;

    // Konstruktør
    public BerryBush() {
        hasBerries = true;
        regrowthTime = 0;
    }

    // Kaldes ved hvert simulationstrin
    @Override
    public void act(World world) {

        // Hvis busken ikke har bær, begynder de at gro tilbage
        if (!hasBerries) {
            regrowthTime++;

            // Efter 10 simulationstrin er bærrene vokset tilbage
            if (regrowthTime >= 10) {
                hasBerries = true;
                regrowthTime = 0;
            }
        }
    }

    // Undersøger om busken har bær
    public boolean hasBerries() {
        return hasBerries;
    }

    // Kaldes når en bjørn spiser bærrene
    public void eatBerries() {
        hasBerries = false;
        regrowthTime = 0;
    }

    // Placerer bærbuske tilfældigt i verdenen
    public static void spawnBerryBush(World world, int amount) {

        Random r = new Random();

        ArrayList<Location> freeLocations = new ArrayList<>();

        int size = world.getSize();

        // Finder alle ledige felter i verdenen
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {

                Location loc = new Location(x, y);

                if (world.isTileEmpty(loc)
                        && !world.containsNonBlocking(loc)) {

                    freeLocations.add(loc);
                }
            }
        }

        // Placerer det ønskede antal buske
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