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

    // Konstruktør
    public Carcass(int meat) {
        this.meat = meat;
        age = 0;
    }

    @Override
    public void act(World world) {

        // Ådslet bliver ældre
        age++;

        // Mister ét kød hvert femte simulationstrin
        if (age % 5 == 0) {
            meat--;
        }

        // Fjerner ådslet, hvis der ikke er mere kød
        if (meat <= 0) {
            removeCarcass(world);
        }
    }

    // Placerer ådsler tilfældigt fra inputfiler
    public static void spawnCarcass(World world, int amount) {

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

            world.setTile(loc, new Carcass(10));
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
                return;
            }

            // Fjerner græsset, så der er plads til ådslet
            else if (object instanceof Grass) {

                world.delete(object);
            }

            // Undgår at slette huler og bærbuske
            else {
                return;
            }
        }

        // Placerer ådslet på feltet
        world.setTile(loc, new Carcass(meat));
    }

    // Kaldes når et dyr spiser af ådslet
    public int eatMeat(World world, int amount) {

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

    // Fjerner ådslet fra verdenen
    private void removeCarcass(World world) {
        world.delete(this);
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