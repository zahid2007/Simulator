import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.Random;

import itumulator.executable.DisplayInformation;
import itumulator.world.Burrow;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.Wolf;
<<<<<<< HEAD
import itumulator.world.World;
=======
import itumulator.world.Bear;
>>>>>>> 348f1517e15ee41c2e14d9df9f419c6a4181a941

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
        /* Viser ulve med grå farve. */
        p.setDisplayInformation(Wolf.class, new DisplayInformation(Color.GRAY, "wolf"));

        // Fortsætter så længe der er mere input i filen
        while (sc.hasNext()) {

            // Indlæser objekttypen og antallet
            String type = sc.next();
            String number = sc.next();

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

            // Opretter objekter afhængigt af typen + mulighed for at også bygge ovenpå med elseif statements
            if (type.equals("grass")) {
                Grass.grassPlant(p, amount);
            } else if (type.equals("burrow")) {
                Burrow.spawnBurrow(p.getWorld(), amount);
<<<<<<< HEAD
            } else if (type.equals("wolf")) {
                /* Finder felter, hvor en ulv kan stå. */
=======

            }} else if (type.equals("wolf")) {
                /* Finder felter, hvor en ulv kan stå. /
>>>>>>> 348f1517e15ee41c2e14d9df9f419c6a4181a941
                World world = p.getWorld();
                ArrayList<Location> freeLocations = new ArrayList<>();

                for (int x = 0; x < world.getSize(); x++) {
                    for (int y = 0; y < world.getSize(); y++) {
                        Location field = new Location(x, y);
                        if (world.isTileEmpty(field)) {
                            freeLocations.add(field);
                        }
                    }
                }
                / Tjekker om der er plads til alle ulvene. /
                if (amount > freeLocations.size()) {
                    throw new IllegalArgumentException("Ikke nok ledige felter til ulvene");
                }


<<<<<<< HEAD
                /* Placerer ulvene på tilfældige, ledige felter. */
                for (int i = 0; i < amount; i++) {
                    Wolf wolf = new Wolf();
                    int index = r.nextInt(freeLocations.size());
                    Location field = freeLocations.remove(index);
                    wolf.spawnAnimal(world, field);
=======
                / Placerer ulvene på tilfældige, ledige felter. */
            for (int i = 0; i < amount; i++) {
                Wolf wolf = new Wolf();
                int index = r.nextInt(freeLocations.size());
                Location field = freeLocations.remove(index);
                wolf.spawnAnimal(world, field);
            }
        }

            } else if (type.equals("bear")) {

                // Læser resten af linjen for eventuelle koordinater
                String coordinates = sc.nextLine().trim();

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
>>>>>>> 348f1517e15ee41c2e14d9df9f419c6a4181a941
                }
            }


        }

        // Lukker scanneren
        sc.close();

        // Returnerer den færdigoprettede simulation
        return p;
    }
}