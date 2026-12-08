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
        p.setDisplayInformation(Grass.class, new DisplayInformation(Color.green, "grass"));


        p.show();
    }
}