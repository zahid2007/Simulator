package itumulator.world;

import java.util.ArrayList;
import java.util.Random;

public class Bear extends Animal {

    // Centrum af bjørnens territorium
    private Location territory;

    // Territoriets størrelse
    private int radius;

    private Random r = new Random();

    // Konstruktør
    public Bear(Location territory) {
        super();
        this.territory = territory;
        radius = 4;
        // Bjørnen starter med 40 energi
        gainEnergy(30);
    }

    @Override
    public void act(World world) {

        // Stopper hvis bjørnen allerede er fjernet
        if (!world.contains(this)) {
            return;
        }

        // Bjørnen mister energi ved hvert simulationstrin
        useEnergy(1);

        // Bjørnen dør, hvis den løber tør for energi
        if (getEnergy() <= 0) {
            die(world);
            return;
        }

        // Bjørnen forsøger at jage
        bearHunt(world);

        // Bjørnen spiser ådsler
        // Metoden arves fra Animal
        eatCarcass(world);

        // Bjørnen spiser bær
        // Metoden arves fra Animal
        eatBerry(world);

        // Bjørnen bevæger sig inden for sit territorium
        move(world);
    }

    // K2-4a: Tilfældig placering af bjørne
    public static void spawnBear(World world, int amount) {

        Random r = new Random();
        ArrayList<Location> freeLocations = new ArrayList<>();

        int size = world.getSize();

        // Gennemgår alle felter i verdenen
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {

                Location loc = new Location(x, y);

                if (world.isTileEmpty(loc)) {
                    freeLocations.add(loc);
                }
            }
        }

        // Placerer det ønskede antal bjørne
        for (int i = 0; i < amount; i++) {

            if (freeLocations.isEmpty()) {
                return;
            }

            int index = r.nextInt(freeLocations.size());
            Location loc = freeLocations.remove(index);

            Bear bear = new Bear(loc);

            // Bruger metoden fra Animal
            bear.spawnAnimal(world, loc);
        }
    }

    // Placering af en bjørn på et bestemt koordinat
    public static void spawnBear(World world, Location loc) {

        if (world.isTileEmpty(loc)) {
            Bear bear = new Bear(loc);
            bear.spawnAnimal(world, loc);
        }
    }

    // K2-4b: Bjørnen jager andre dyr
    private void bearHunt(World world) {

        Location current = world.getLocation(this);

        // Undersøger de omkringliggende felter
        for (Location loc : world.getSurroundingTiles(current)) {

            Object prey = world.getTile(loc);

            // Undersøger om objektet er et dyr,
            // men ikke en anden bjørn
            if (prey instanceof Animal
                    && !(prey instanceof Bear)
                    && insideTerritory(loc)) {

                Animal animal = (Animal) prey;

                // Byttet dør og efterlader et ådsel
                animal.die(world);

                // Bjørnen bevæger sig hen til byttet
                if (world.isTileEmpty(loc)) {
                    world.move(this, loc);
                }

                // Bjørnen jager kun ét dyr ad gangen
                return;
            }
        }
    }

    // K2-5a: Undersøger om et felt er inden for territoriet
    public boolean insideTerritory(Location loc) {

        // Genbruger distance-metoden fra Animal
        return distance(territory, loc) <= radius;
    }

    // Bjørnens bevægelse
    private void move(World world) {

        Location current = world.getLocation(this);

        ArrayList<Location> freeLocations = new ArrayList<>();

        for (Location loc : world.getSurroundingTiles(current)) {

            if (world.isTileEmpty(loc) && insideTerritory(loc)) {

                // Undersøger om feltet indeholder mad
                if (world.containsNonBlocking(loc)) {

                    Object food = world.getNonBlocking(loc);

                    // Prioriterer ådsler
                    if (food instanceof Carcass) {
                        world.move(this, loc);
                        return;
                    }

                    // Prioriterer buske med bær
                    if (food instanceof BerryBush) {

                        BerryBush bush = (BerryBush) food;

                        if (bush.hasBerries()) {
                            world.move(this, loc);
                            return;
                        }
                    }
                }

                // Gemmer feltet til tilfældig bevægelse
                freeLocations.add(loc);
            }
        }

        // Bevæger sig tilfældigt, hvis der ikke er mad
        if (!freeLocations.isEmpty()) {

            int index = r.nextInt(freeLocations.size());
            Location loc = freeLocations.get(index);

            world.move(this, loc);
        }
    }

    // Returnerer territoriets centrum
    public Location getTerritory() {
        return territory;
    }
    // Bjørnen efterlader 30 kød
    @Override
    protected int getMeatAmount() {
        return 30;
    }
}