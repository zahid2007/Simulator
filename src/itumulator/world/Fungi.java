package itumulator.world;

import itumulator.simulator.Actor;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import java.awt.Color;

public class Fungi implements Actor, NonBlocking,
        DynamicDisplayInformationProvider {

    // Svampens resterende levetid
    private int lifetime;

    // Hvor langt svampen kan sprede sine sporer
    private int radius = 3;

    // Konstruktør
    public Fungi(int carcassSize) {

        // Større ådsler giver længere levetid
        lifetime = carcassSize * 2;
    }

    @Override
    public void act(World world) {

        // Stopper hvis svampen allerede er fjernet
        if (!world.contains(this)) {
            return;
        }

        // Svampen forsøger at sprede sig
        spread(world, world.getLocation(this));

        // Svampens levetid bliver kortere
        lifetime--;

        // Svampen dør, når levetiden udløber
        if (lifetime <= 0) {
            die(world);
        }
    }

    // K3-2b: Spreder sporer til nærliggende ådsler
    public void spread(World world, Location position) {

        for (Location loc :
                world.getSurroundingTiles(position, radius)) {

            if (world.containsNonBlocking(loc)) {

                Object object = world.getNonBlocking(loc);

                if (object instanceof Carcass) {

                    Carcass carcass = (Carcass) object;

                    // Svampen spreder sig kun til ådsler
                    // som ikke allerede indeholder en svamp
                    if (!carcass.hasFungi()) {

                        // 10 % sandsynlighed for spredning
                        if (Math.random() < 0.1) {
                            carcass.addFungi();
                        }
                    }
                }
            }
        }
    }

    // Fjerner svampen fra verdenen
    private void die(World world) {

        Location position = world.getLocation(this);

        world.delete(this);

        // KF3-1a: Græs opstår, når svampen dør
        if (!world.containsNonBlocking(position)) {
            world.setTile(position, new Grass());
        }
    }

    // Returnerer svampens resterende levetid
    public int getLifetime() {
        return lifetime;
    }

    // Bestemmer svampens udseende
    @Override
    public DisplayInformation getInformation() {

        if (lifetime > 5) {
            return new DisplayInformation(Color.GRAY, "fungi");
        }

        return new DisplayInformation(Color.GRAY, "fungi-small");
    }
}