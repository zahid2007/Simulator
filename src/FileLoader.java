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
import itumulator.world.Bear;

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

        p.setDisplayInformation(Bear.class,
                new DisplayInformation(Color.ORANGE, "bear"));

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

            // Opretter objekter afhængigt af typen
            if (type.equals("grass")) {

                Grass.grassPlant(p, amount);

            } else if (type.equals("burrow")) {

                Burrow.spawnBurrow(p.getWorld(), amount);

            } else if (type.equals("wolf")) {

                // Opretter en ulv og placerer den på (0, 0)
                Wolf wolf = new Wolf();
                wolf.spawnAnimal(p.getWorld(), new Location(0, 0));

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
                }
            }
        }

        // Lukker scanneren
        sc.close();

        // Returnerer den færdigoprettede simulation
        return p;
    }
}