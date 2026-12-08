import java.awt.Color;
import java.util.Random;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;

public class Main {

    public static void main(String[] args) {
        int size = 5;
        Program p = new Program(size, 800, 75);

        World w = p.getWorld();
        w.setTile(new Location(2, 3), new Grass());

        // Create a number of People objects and add them to randomly assigned tiles
        int persons = 5;
        Random r = new Random();

        for (int i = 0; i < persons; ++i) {
            int x = r.nextInt(0, size);
            int y = r.nextInt(0, size);
            Location loc = new Location(x, y);

            // Make sure the location (loc) is an empty tile
            while (!w.isTileEmpty(loc)) {
                x = r.nextInt(0, size);
                y = r.nextInt(0, size);
                loc = new Location(x, y);
            }

            w.setTile(loc, new Person());
        }

        p.setDisplayInformation(Grass.class, new DisplayInformation(Color.green, "grass"));
        //p.setDisplayInformation(Person.class, new DisplayInformation(Color.red));
        //p.setDisplayInformation(Rabbit.class, new DisplayInformation(color.white, imageKey: "rabbit"));

        p.show();
    }
}