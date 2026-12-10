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

    public static Program load(String fileName)
            throws FileNotFoundException {

        // Åbner inputfilen
        Scanner sc = new Scanner(new File(fileName));
        Random r = new Random();

        // Indlæser verdens størrelse
        int size = sc.nextInt();

        // Opretter simulationen
        Program p = new Program(size, 800, 75);

        // Registrerer dyrenes udseende
        p.setDisplayInformation(Wolf.class,
                new DisplayInformation(Color.GRAY, "wolf"));

        /* Viser ulvehulen */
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

        // Fortsætter så længe der er mere input i filen
        while (sc.hasNext()) {

            // Indlæser objekttypen og antallet
            String type = sc.next().toLowerCase();
            String number = sc.next();

            // Undersøger om ådslet skal indeholde en svamp
            boolean withFungi = false;

            if (type.equals("carcass") && number.equals("fungi")) {

                withFungi = true;

                // Indlæser det faktiske antal ådsler
                number = sc.next();
            }

            int amount;

            // Tjekker om antallet er angivet som et interval
            if (number.contains("-")) {

                // Deler intervallet op i minimum og maksimum
                String[] interval = number.split("-");

                int min = Integer.parseInt(interval[0]);
                int max = Integer.parseInt(interval[1]);

                // Vælger et tilfældigt antal mellem min og max
                amount = r.nextInt(min, max + 1);

            } else {

                // Omdanner teksten til et heltal
                amount = Integer.parseInt(number);
            }

            // Opretter objekter afhængigt af typen
            if (type.equals("grass")) {

                Grass.grassPlant(p, amount);

            } else if (type.equals("burrow")) {

                Burrow.spawnBurrow(p.getWorld(), amount);

            } else if (type.equals("carcass")) {

                // Placerer ådsler med eller uden svampe
                Carcass.spawnCarcass(p.getWorld(), amount, withFungi);

            } else if (type.equals("wolf")) {

                World world = p.getWorld();
                ArrayList<Location> freeLocations = new ArrayList<>();

                /* Finder felter hvor en ulv kan stå */
                for (int x = 0; x < world.getSize(); x++) {
                    for (int y = 0; y < world.getSize(); y++) {

                        Location field = new Location(x, y);

                        if (world.isTileEmpty(field)) {
                            freeLocations.add(field);
                        }
                    }
                }

                /* Tjekker om der er plads til alle ulvene */
                if (amount > freeLocations.size()) {
                    throw new IllegalArgumentException(
                            "Ikke nok ledige felter til ulvene");
                }

                /* Giver ulvene fra samme linje samme flok */
                for (int i = 0; i < amount; i++) {

                    Wolf wolf = new Wolf();
                    wolf.joinPack(nextPackIsA);

                    int index = r.nextInt(freeLocations.size());
                    Location field = freeLocations.remove(index);

                    wolf.spawnAnimal(world, field);
                }

                /* Skifter flok til næste ulvelinje */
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

<<<<<<< Updated upstream
            // Læser resten af linjen for eventuelle koordinater
                String coordinates = "";
                if (sc.hasNextLine()) {
                    coordinates = sc.nextLine().trim();
                }
=======
                // Læser resten af linjen for eventuelle koordinater
                String coordinates = sc.hasNextLine()
                        ? sc.nextLine().trim()
                        : "";
>>>>>>> Stashed changes

                // Tjekker om der er angivet en bestemt startplacering
                if (coordinates.startsWith("(")) {

                    // Fjerner parenteserne
                    coordinates = coordinates.replace("(", "");
                    coordinates = coordinates.replace(")", "");

                    // Deler koordinaterne op i x og y
                    String[] parts = coordinates.split(",");

                    int x = Integer.parseInt(parts[0].trim());
                    int y = Integer.parseInt(parts[1].trim());

                    // Placerer bjørnen på det angivne koordinat
                    Bear.spawnBear(p.getWorld(), new Location(x, y));

                } else {

                    // Placerer bjørne tilfældigt
                    Bear.spawnBear(p.getWorld(), amount);
                }

            } else if (type.equals("berry")) {

                // Placerer bærbuske tilfældigt
                BerryBush.spawnBerryBush(p.getWorld(), amount);
            }
        }

        // Lukker scanneren
        sc.close();

        // Returnerer den færdigoprettede simulation
        return p;
    }
}