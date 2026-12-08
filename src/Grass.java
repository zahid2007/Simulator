import java.awt.Color;
import java.util.ArrayList;
import java.util.Random;

import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import itumulator.world.Location;
import itumulator.executable.Program;
import itumulator.executable.DisplayInformation;

public class Grass implements Actor, NonBlocking {

    private Random r = new Random();

    // Planter et bestemt antal græsobjekter tilfældigt i verdenen
    public static void grassPlant(Program p, int amount) {

        // Henter verdenen og dens størrelse
        World world = p.getWorld();
        int size = world.getSize();
        Random r = new Random();

        // Opretter en liste til alle ledige felter
        ArrayList<Location> freeLocations = new ArrayList<>();

        // Gennemgår alle koordinater i verdenen
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {

                Location loc = new Location(x, y);

                // Tjekker om feltet er ledigt,
                // og om der allerede ligger et NonBlocking-objekt
                if (world.isTileEmpty(loc)
                        && !world.containsNonBlocking(loc)) {

                    // Tilføjer det ledige felt til listen
                    freeLocations.add(loc);
                }
            }
        }

        // Sikrer at der er plads til det ønskede antal græsobjekter
        if (amount > freeLocations.size()) {
            throw new IllegalArgumentException(
                    "Not enough space for grass");
        }

        // Gentager placeringen indtil det ønskede antal er plantet
        for (int i = 0; i < amount; i++) {

            // Vælger et tilfældigt indeks fra listen
            int index = r.nextInt(freeLocations.size());

            // Henter og fjerner feltet fra listen,
            // så det samme felt ikke kan vælges igen
            Location loc = freeLocations.remove(index);

            // Opretter og placerer et nyt græsobjekt
            world.setTile(loc, new Grass());
        }

        // Bestemmer hvordan græs skal vises i simulationen
        p.setDisplayInformation(Grass.class,
                new DisplayInformation(Color.green, "grass"));
    }

    // Kaldes automatisk ved hvert simulationstrin
    @Override
    public void act(World world) {

        // Græsset har 5 % sandsynlighed for at forsøge at sprede sig
        if (r.nextInt(100) < 5) {
            spread(world);
        }
    }

    // Spreder græsset til et tilfældigt ledigt nabofelt
    private void spread(World world) {

        // Finder græsobjektets nuværende placering
        Location current = world.getLocation(this);

        // Opretter en liste til ledige omkringliggende felter
        ArrayList<Location> freeLocations = new ArrayList<>();

        // Gennemgår alle omkringliggende felter
        for (Location loc : world.getSurroundingTiles(current)) {

            // Tjekker om feltet er ledigt og ikke indeholder
            // græs eller andre NonBlocking-objekter
            if (world.isTileEmpty(loc)
                    && !world.containsNonBlocking(loc)) {

                freeLocations.add(loc);
            }
        }

        // Sikrer at der er mindst ét ledigt felt
        if (!freeLocations.isEmpty()) {

            // Vælger et tilfældigt ledigt felt
            int index = r.nextInt(freeLocations.size());

            Location newLocation = freeLocations.get(index);

            // Spreder græsset ved at oprette et nyt græsobjekt
            world.setTile(newLocation, new Grass());
        }
    }
}