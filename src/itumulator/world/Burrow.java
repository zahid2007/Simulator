package itumulator.world;

import itumulator.simulator.Actor;
import java.util.ArrayList;
import java.util.Random;

public class Burrow implements Actor, NonBlocking {

    // Liste over alle dyr, der er tilknyttet hulen
    private ArrayList<Animal> animals;

    // Konstruktør - opretter en hule med en tom liste
    public Burrow() {
        animals = new ArrayList<>();
    }

    // Kaldes ved hvert simulationstrin
    // Hulen skal ikke selv foretage nogen handlinger endnu
    @Override
    public void act(World world) {

    }

    // K1-3a: Placerer et bestemt antal huler tilfældigt i verdenen
    public static void spawnBurrow(World world, int amount) {

        Random r = new Random();

        // Liste over alle tilgængelige placeringer
        ArrayList<Location> freeLocations = new ArrayList<>();

        // Henter størrelsen på verdenen
        int size = world.getSize();

        // Gennemgår alle koordinater i verdenen
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {

                Location loc = new Location(x, y);

                // Tjekker om feltet er ledigt, og om der
                // allerede findes græs eller en anden hule
                if (world.isTileEmpty(loc)
                        && !world.containsNonBlocking(loc)) {

                    // Tilføjer den ledige placering til listen
                    freeLocations.add(loc);
                }
            }
        }

        // Opretter det ønskede antal huler
        for (int i = 0; i < amount; i++) {

            // Stopper metoden, hvis der ikke er mere plads
            if (freeLocations.isEmpty()) {
                return;
            }

            // Vælger et tilfældigt indeks fra listen
            int index = r.nextInt(freeLocations.size());

            // Henter og fjerner placeringen fra listen,
            // så den ikke kan vælges igen
            Location loc = freeLocations.remove(index);

            // Opretter en ny hule på den valgte placering
            world.setTile(loc, new Burrow());
        }
    }

    // K1-2f: Tilknytter et dyr til hulen,
    // hvis dyret ikke allerede er tilknyttet
    public void addAnimal(Animal animal) {
        if (!animals.contains(animal)) {
            animals.add(animal);
        }
    }

    // Fjerner et dyr fra hulen, eksempelvis hvis dyret dør
    public void removeAnimal(Animal animal) {
        animals.remove(animal);
    }

    // Undersøger om et bestemt dyr er tilknyttet hulen
    public boolean containsAnimal(Animal animal) {
        return animals.contains(animal);
    }

    // Returnerer antallet af dyr, der er tilknyttet hulen
    public int getAmountOfAnimals() {
        return animals.size();
    }

    // K1-3b er understøttet gennem NonBlocking,
    // som gør det muligt for dyr at stå oven på hulen.
}