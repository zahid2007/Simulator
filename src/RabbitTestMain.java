import java.awt.Color;
import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.*;
import itumulator.world.Grass;
import itumulator.world.Rabbit;

public static void main(String[] args) {
    Program p = new Program(5, 800, 75);
    World world = p.getWorld();

    p.setDisplayInformation(Grass.class, new DisplayInformation(Color.GREEN, "grass"));
    p.setDisplayInformation(Rabbit.class, new DisplayInformation(Color.WHITE, "rabbit-large"));
    p.setDisplayInformation(Burrow.class, new DisplayInformation(Color.DARK_GRAY, "hole"));

    Location home = new Location(2, 2);
    Location food = new Location(3, 2);

    world.setTile(home, new Grass());
    world.setTile(food, new Grass());

    Rabbit rabbit = new Rabbit();
    rabbit.spawnAnimal(world, home);

    rabbit.act(world);
    rabbit.act(world);
    world.setNight();

    p.show();
}