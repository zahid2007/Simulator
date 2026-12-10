import java.awt.Color;
import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.Burrow;
import itumulator.world.Location;
import itumulator.world.World;

public class RabbitTestMain {
    public static void main(String[] args) {
        Program p = new Program(5, 800, 75);
        World world = p.getWorld();
        Location field = new Location(2, 2);

        p.setDisplayInformation(Grass.class, new DisplayInformation(Color.GREEN, "grass"));
        p.setDisplayInformation(Rabbit.class, new DisplayInformation(Color.WHITE, "rabbit-large"));
        p.setDisplayInformation(Burrow.class, new DisplayInformation(Color.DARK_GRAY, "hole"));

        world.setTile(new Location(3, 2), new Grass());
        new Rabbit().spawnAnimal(world, field);


        p.show();
    }
}