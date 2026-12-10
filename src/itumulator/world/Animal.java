package itumulator.world;

import itumulator.simulator.Actor;

import java.util.ArrayList;

public abstract class Animal implements Actor {

    private int energy;


    public Animal(){
        energy = 10;

    }

    /**
     * Places the offspring on the selected tile if there is room
     * @param world the world where the offspring is placed
     * @param location the selected tile
     * @param offspring the animal to place
     */
    protected void spawnEgg(World world, Location location, Animal offspring) {
        if (world.isTileEmpty(location)) {
            offspring.spawnAnimal(world, location);
        }
    }

    protected int getEnergy(){
            return energy;
    }
    protected void gainEnergy(int amount){
         energy = energy + amount;
    }
    protected void useEnergy(int cost){
        energy = energy - cost;
    }

    protected void eat(){
        gainEnergy(1);
    }
    // Dyret spiser bær fra en bærbusk
    protected void eatBerry(World world) {

        Location position = world.getLocation(this);

        if (world.containsNonBlocking(position)) {

            Object food = world.getNonBlocking(position);

            if (food instanceof BerryBush) {

                BerryBush bush = (BerryBush) food;

                // Tjekker om busken har bær
                if (bush.hasBerries()) {

                    bush.eatBerries();

                    // Bær giver 2 energi
                    gainEnergy(5);
                }
            }
        }
    }
    // Dyret spiser kød fra et ådsel
    protected void eatCarcass(World world) {

        Location position = world.getLocation(this);

        // Tjekker om der findes et NonBlocking-objekt
        if (world.containsNonBlocking(position)) {

            Object food = world.getNonBlocking(position);

            // Tjekker om objektet er et ådsel
            if (food instanceof Carcass) {

                Carcass carcass = (Carcass) food;

                // Spiser op til 5 kød fra ådslet
                int eaten = carcass.eatMeat(world, 10);

                // Dyret får energi svarende til kødet
                gainEnergy(eaten);
            }
        }
    }
    // Dyret spiser græs
    protected void eatGrass(World world) {

        // Henter dyrets nuværende placering
        Location position = world.getLocation(this);

        // Tjekker om der findes et NonBlocking-objekt
        if (world.containsNonBlocking(position)) {

            Object food = world.getNonBlocking(position);

            // Tjekker om objektet er græs
            if (food instanceof Grass) {

                // Fjerner græsset fra verdenen
                world.delete(food);

                // Dyret får energi fra græsset
                gainEnergy(2);
            }
        }
    }

    /* Placerer dyret på det valgte felt. */
    public void spawnAnimal(World world, Location location) {
        world.setTile(location, this);
    }

    @Override
    public abstract void act(World world);

    // Standardmængde af kød, som et dyr efterlader
    protected int getMeatAmount() {
        return 10;
    }

    // Dyret dør og efterlader et ådsel
    protected void die(World world) {

        Location position = world.getLocation(this);

        world.delete(this);

        Carcass.addCarcass(world, position, getMeatAmount());
    }

    /* Beregner afstanden mellem to felter når dyret kan gå diagonalt */
    protected int distance(Location from, Location to) {
        int dx = Math.abs(to.getX() - from.getX());
        int dy = Math.abs(to.getY() - from.getY());
        return Math.max(dx, dy);
    }
}
