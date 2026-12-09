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
        radius = 2;
    }

    @Override
    public void act(World world) {

        // Bjørnen mister energi ved hvert simulationstrin
        useEnergy(1);

        // Bjørnen dør, hvis den løber tør for energi
        if (getEnergy() <= 0) {
            die(world);
            return;
        }

        // Bjørnen forsøger at jage
        bearHunt(world);

        // Bjørnen forsøger at spise bær
        berryEat(world);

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
            if (prey instanceof Animal && !(prey instanceof Bear)) {

                // Fjerner byttet fra verdenen
                Animal animal = (Animal) prey;
                animal.die(world);

                // Bjørnen får energi fra byttet
                gainEnergy(5);

                // Bjørnen spiser kun ét dyr ad gangen
                return;
            }
        }
    }

    // K2-6a: Bjørnen spiser bær fra buske
    private void berryEat(World world) {

        // Henter bjørnens nuværende placering
        Location current = world.getLocation(this);

        // Undersøger om der er et NonBlocking-objekt
        if (world.containsNonBlocking(current)) {

            Object food = world.getNonBlocking(current);

            // Undersøger om objektet er en bærbusk
            if (food instanceof BerryBush) {

                BerryBush bush = (BerryBush) food;

                // Tjekker om busken har bær
                if (bush.hasBerries()) {

                    // Spiser bærrene
                    bush.eatBerries();

                    // Bær giver mindre energi end kød
                    gainEnergy(2);
                }
            }
        }
    }

    // K2-5a: Undersøger om et felt er inden for territoriet
    public boolean insideTerritory(Location loc) {

        int xDistance = Math.abs(loc.getX() - territory.getX());
        int yDistance = Math.abs(loc.getY() - territory.getY());

        return xDistance <= radius && yDistance <= radius;
    }

    // Bjørnens bevægelse
    private void move(World world) {

        Location current = world.getLocation(this);

        ArrayList<Location> freeLocations = new ArrayList<>();

        // Finder ledige nabofelter inden for territoriet
        for (Location loc : world.getSurroundingTiles(current)) {

            if (world.isTileEmpty(loc) && insideTerritory(loc)) {
                freeLocations.add(loc);
            }
        }

        // Flytter bjørnen til et tilfældigt ledigt felt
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
}