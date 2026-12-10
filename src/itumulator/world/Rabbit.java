package itumulator.world;

public class Rabbit extends Animal {

    private int age = 0;
    int energyCost = 1;
    private Burrow burrow;

    /**
     * Looks for grass during the day and dies if it runs out of energy
     * @param world the world where the rabbit acts
     */
    @Override
    public void act(World world) {
        if (!world.contains(this)) {
            return;
        }

        if (world.getCurrentTime() == World.getTotalDayDuration() - 1) {
            age++;
        }

        if (world.isNight()) {
            returnToBurrow(world);
            return;
        }

        Location position = world.getLocation(this);
        Object food = world.getNonBlocking(position);

        /* Looks for grass on a free neighboring tile */
        if (!(food instanceof Grass)) {
            for (Location field : world.getEmptySurroundingTiles(position)) {
                Object onTile = world.getNonBlocking(field);
                if (onTile instanceof Grass) {
                    world.move(this, field);
                    food = onTile;
                    break;
                }
            }
        }

        if (food instanceof Grass) {
            world.delete(food);
            gainEnergy(1);
            if (Math.random() < 0.10) {
                rabbitEgg(world);
            }
        } else {
            if (age >= 3) {
                energyCost = 2;
            }
            useEnergy(energyCost);
        }

        if (getEnergy() <= 0) {
            die(world);
        }
        rabbitBurrow(world);
    }

    //rabbitSpawn();Kaniner kan placeres på kortet når input filerne beskriver dette. Kaniner skal
    //blot tilfældigt placeres

    //rabitEnergy(); Kaniners alder bestemmer hvor meget energi de har.

    //rabbitEat();Kaniner lever af græs som de spiser i løbet af dagen, uden mad dør en kanin.

    //rabbitAge();Kaniner kan dø, hvilket resulterer I at de fjernes fra verdenen.

    /**
     * Spawns a young rabbit on a free neighboring tile
     * @param world the world where the young rabbit is placed
     */
    private void rabbitEgg(World world) {
        Location position = world.getLocation(this);

        for (Location field : world.getEmptySurroundingTiles(position)) {
            spawnEgg(world, field, new Rabbit());
            return;
        }
    }

    /**
     * Joins or builds a rabbit burrow on the current tile
     * @param world the world where the rabbit looks for a burrow
     */
    private void rabbitBurrow(World world) {
        if (burrow != null) {
            return;
        }

        Location position = world.getLocation(this);
        Object onTile = world.getNonBlocking(position);

        if (onTile instanceof Burrow && !(onTile instanceof WolfDen)) {
            burrow = (Burrow) onTile;
        } else if (onTile == null) {
            burrow = new Burrow();
            world.setTile(position, burrow);
        }

        if (burrow != null) {
            burrow.addAnimal(this);
        }
    }

    /**
     * Moves the rabbit one step closer to its burrow
     * @param world the world where the rabbit moves
     */
    private void returnToBurrow(World world) {
        if (burrow == null) {
            return;
        }

        Location position = world.getLocation(this);
        Location target = world.getLocation(burrow);
        Location bestField = position;

        for (Location field : world.getEmptySurroundingTiles(position)) {
            if (distance(field, target) < distance(bestField, target)) {
                bestField = field;
            }
        }

        if (bestField != position) {
            world.move(this, bestField);
        }
    }
    // Kaninen efterlader 5 kød
    @Override
    protected int getMeatAmount() {
        return 5;
    }
}
