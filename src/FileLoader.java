import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.Random;
import java.util.ArrayList;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.*;
import itumulator.world.Carcass;
import itumulator.world.Grass;

public class FileLoader {

    /**
     * Loads a scenario from an input file and sets up the simulation
     * @param fileName the path to the input file
     * @return the configured program with the initial objects in place
     * @throws FileNotFoundException if the input file cannot be opened
     */
    public static Program load(String fileName)
            throws FileNotFoundException {

        /* Opens the input file */
        Scanner sc = new Scanner(new File(fileName));
        Random r = new Random();

        /* Reads the size of the world */
        int size = sc.nextInt();

        /* Creates the simulation */
        Program p = new Program(size, 800, 75);

        /* Registers how objects are displayed */
        p.setDisplayInformation(Wolf.class,
                new DisplayInformation(Color.GRAY, "wolf"));

        /* Uses the hole image for wolf dens */
        p.setDisplayInformation(WolfDen.class,
                new DisplayInformation(Color.DARK_GRAY, "hole"));

        p.setDisplayInformation(Burrow.class,
                new DisplayInformation(Color.DARK_GRAY, "hole"));

        p.setDisplayInformation(Bear.class,
                new DisplayInformation(Color.ORANGE, "bear"));

        p.setDisplayInformation(BerryBush.class,
                new DisplayInformation(Color.GREEN, "bush-berries"));

        p.setDisplayInformation(Carcass.class,
                new DisplayInformation(Color.RED, "carcass"));

        p.setDisplayInformation(Rabbit.class,
                new DisplayInformation(Color.WHITE, "rabbit-large"));

        boolean nextPackIsA = true;

        /* Reads entries until the end of the file */
        while (sc.hasNext()) {

            /* Reads the object type and the next token */
            String type = sc.next().toLowerCase();
            String number = sc.next();

            /* Checks whether the carcasses should contain fungi */
            boolean withFungi = false;

            if (type.equals("carcass") && number.equals("fungi")) {

                withFungi = true;

                /* Reads the count after the fungi keyword */
                number = sc.next();
            }

            int amount;

            /* Checks whether the count is given as a range */
            if (number.contains("-")) {

                /* Splits the range into its minimum and maximum */
                String[] interval = number.split("-");

                int min = Integer.parseInt(interval[0]);
                int max = Integer.parseInt(interval[1]);

                /* Picks a random count including both limits */
                amount = r.nextInt(min, max + 1);

            } else {

                /* Converts a fixed count to an integer */
                amount = Integer.parseInt(number);
            }

            /* Creates objects according to their type */
            if (type.equals("grass")) {

                Grass.grassPlant(p, amount);

            } else if (type.equals("burrow")) {

                Burrow.spawnBurrow(p.getWorld(), amount);

            } else if (type.equals("carcass")) {

                /* Places carcasses with or without fungi */
                Carcass.spawnCarcass(p.getWorld(), amount, withFungi);

            } else if (type.equals("wolf")) {

                World world = p.getWorld();
                ArrayList<Location> freeLocations = new ArrayList<>();

                /* Finds tiles where a wolf can stand */
                for (int x = 0; x < world.getSize(); x++) {
                    for (int y = 0; y < world.getSize(); y++) {

                        Location field = new Location(x, y);

                        if (world.isTileEmpty(field)) {
                            freeLocations.add(field);
                        }
                    }
                }

                /* Checks whether there is room for all the wolves */
                if (amount > freeLocations.size()) {
                    throw new IllegalArgumentException(
                            "not enough space for wolf");
                }

                /* Assigns wolves from the same input line to the same pack */
                for (int i = 0; i < amount; i++) {

                    Wolf wolf = new Wolf();
                    wolf.joinPack(nextPackIsA);

                    int index = r.nextInt(freeLocations.size());
                    Location field = freeLocations.remove(index);

                    wolf.spawnAnimal(world, field);
                }

                /* Switches packs for the next wolf entry */
                nextPackIsA = !nextPackIsA;

            } else if (type.equals("rabbit")) {

                World world = p.getWorld();
                ArrayList<Location> freeLocations = new ArrayList<>();

                /* Finds tiles where a rabbit can stand */
                for (int x = 0; x < world.getSize(); x++) {
                    for (int y = 0; y < world.getSize(); y++) {

                        Location field = new Location(x, y);

                        if (world.isTileEmpty(field)) {
                            freeLocations.add(field);
                        }
                    }
                }

                if (amount > freeLocations.size()) {
                    throw new IllegalArgumentException(
                            "Not enough free tiles for the rabbits");
                }

                /* Places each rabbit on a different random tile */
                for (int i = 0; i < amount; i++) {

                    int index = r.nextInt(freeLocations.size());
                    Location field = freeLocations.remove(index);

                    new Rabbit().spawnAnimal(world, field);
                }

            } else if (type.equals("bear")) {

                /* Reads optional coordinates from the rest of the line */
                String coordinates = "";
                if (sc.hasNextLine()) {
                    coordinates = sc.nextLine().trim();
                }

                /* Checks whether a starting location was specified */
                if (coordinates.startsWith("(")) {

                    /* Removes the parentheses */
                    coordinates = coordinates.replace("(", "");
                    coordinates = coordinates.replace(")", "");

                    /* Splits the coordinates into x and y */
                    String[] parts = coordinates.split(",");

                    int x = Integer.parseInt(parts[0].trim());
                    int y = Integer.parseInt(parts[1].trim());

                    /* Places the bear at the specified location */
                    Bear.spawnBear(p.getWorld(), new Location(x, y));

                } else {

                    /* Places bears at random locations */
                    Bear.spawnBear(p.getWorld(), amount);
                }

            } else if (type.equals("berry")) {

                /* Places berry bushes at random locations */
                BerryBush.spawnBerryBush(p.getWorld(), amount);
            }
        }

        /* Closes the scanner */
        sc.close();

        /* Returns the configured simulation */
        return p;
    }
}