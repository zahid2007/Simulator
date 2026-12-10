package itumulator.world;

import itumulator.simulator.Actor;
import java.util.ArrayList;
import java.util.Random;
import java.awt.Color;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;

public class Carcass implements Actor, NonBlocking,
        DynamicDisplayInformationProvider {

    // Mængden af kød i ådslet
    private int meat;

    // Tæller tiden siden ådslet blev oprettet
    private int age;

    // Ådslets oprindelige mængde kød
    private int originalMeat;

    // Svampen som eventuelt lever i ådslet
    private Fungi fungi;

    // Konstruktør
    public Carcass(int meat) {
        this.meat = meat;
        originalMeat = meat;
        age = 0;
        fungi = null;
    }

    @Override
    public void act(World world) {

        // Stopper hvis ådslet allerede er fjernet
        if (!world.contains(this)) {
            return;
        }

        // Ådslet bliver ældre
        age++;

        // 1 % sandsynlighed for at en svamp opstår
        if (!hasFungi() && Math.random() < 0.01) {
            addFungi();
        }

        // Ådsler med svampe nedbrydes hurtigere
        if (hasFungi()) {

            // Mister ét kød hvert andet simulationstrin
            if (age % 2 == 0) {
                meat--;
            }

        } else {

            // Mister ét kød hvert femte simulationstrin
            if (age % 5 == 0) {
                meat--;
            }
        }

        // Fjerner ådslet, hvis der ikke er mere kød
        if (meat <= 0) {
            removeCarcass(world);
        }
    }

    // Placerer almindelige ådsler fra inputfiler
    public static void spawnCarcass(World world, int amount) {

        spawnCarcass(world, amount, false);
    }

    // Placerer ådsler med eller uden svampe
    public static void spawnCarcass(World world, int amount,
                                    boolean withFungi) {

        Random r = new Random();

        ArrayList<Location> freeLocations = new ArrayList<>();

        int size = world.getSize();

        // Gennemgår alle felter i verdenen
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {

                Location loc = new Location(x, y);

                // Tjekker om feltet er ledigt
                if (world.isTileEmpty(loc)
                        && !world.containsNonBlocking(loc)) {

                    freeLocations.add(loc);
                }
            }
        }

        // Placerer det ønskede antal ådsler
        for (int i = 0; i < amount; i++) {

            if (freeLocations.isEmpty()) {
                return;
            }

            int index = r.nextInt(freeLocations.size());
            Location loc = freeLocations.remove(index);

            Carcass carcass = new Carcass(10);

            // Tilføjer svamp hvis inputfilen beskriver det
            if (withFungi) {
                carcass.addFungi();
            }

            world.setTile(loc, carcass);
        }
    }

    // Opretter et ådsel på en bestemt placering
    public static void addCarcass(World world, Location loc, int meat) {

        // Undersøger om feltet indeholder et NonBlocking-objekt
        if (world.containsNonBlocking(loc)) {

            Object object = world.getNonBlocking(loc);

            // Hvis der allerede ligger et ådsel, tilføjes kødet
            if (object instanceof Carcass) {

                Carcass carcass = (Carcass) object;

                carcass.meat += meat;
                carcass.originalMeat += meat;

                return;
            }

            // Fjerner græsset, så der er plads til ådslet
            else if (object instanceof Grass) {

                world.delete(object);
            }

            // Hvis feltet indeholder en hule, busk eller svamp
            else {

                // Finder et ledigt nabofelt til ådslet
                for (Location field : world.getSurroundingTiles(loc)) {

                    if (world.isTileEmpty(field)
                            && !world.containsNonBlocking(field)) {

                        world.setTile(field, new Carcass(meat));
                        return;
                    }
                }

                // Hvis ingen nabofelter er ledige,
                // undersøges om der ligger græs på et nabofelt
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

        // Placerer ådslet på feltet hvor dyret døde
        world.setTile(loc, new Carcass(meat));
    }

    // Kaldes når et dyr spiser af ådslet
    public int eatMeat(World world, int amount) {

        // Undgår ugyldige mængder
        if (amount <= 0 || !world.contains(this)) {
            return 0;
        }

        int eaten = amount;

        // Dyret kan ikke spise mere kød, end der findes
        if (amount > meat) {
            eaten = meat;
        }

        meat -= eaten;

        // Fjerner ådslet, hvis alt kødet er spist
        if (meat <= 0) {
            removeCarcass(world);
        }

        // Returnerer den mængde kød, dyret har spist
        return eaten;
    }

    // K3-2a: Undersøger om ådslet indeholder en svamp
    public boolean hasFungi() {

        return fungi != null;
    }

    // K3-2a: Tilføjer en svamp til ådslet
    public void addFungi() {

        if (!hasFungi()) {

            // Svampens levetid afhænger af ådslets størrelse
            fungi = new Fungi(originalMeat);
        }
    }

    // Fjerner ådslet fra verdenen
    private void removeCarcass(World world) {

        // Gemmer ådslets placering
        Location position = world.getLocation(this);

        // Fjerner ådslet
        world.delete(this);

        // Placerer svampen, hvis ådslet indeholdt en
        if (hasFungi()) {

            world.setTile(position, fungi);
        }
    }

    // Returnerer den resterende mængde kød
    public int getMeat() {
        return meat;
    }

    // Returnerer ådslets alder
    public int getAge() {
        return age;
    }

    // Bestemmer ådslets udseende ud fra mængden af kød
    @Override
    public DisplayInformation getInformation() {

        // Stort ådsel
        if (meat > 5) {
            return new DisplayInformation(Color.RED, "carcass");
        }

        // Lille ådsel
        else {
            return new DisplayInformation(Color.RED, "carcass-small");
        }
    }
}