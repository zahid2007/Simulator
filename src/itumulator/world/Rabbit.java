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

        /* Looks for grass */
        if (!(food instanceof Grass)) {
            moveTowardGrass(world);
            food = world.getNonBlocking(world.getLocation(this));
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

    /**
     * Moves the rabbit one step toward the nearest free tile with grass
     * @param world the world where the rabbit searches for grass
     */
    private void moveTowardGrass(World world) {
        Location position = world.getLocation(this);
        Location target = null;

        for (Location field : world.getSurroundingTiles(position, world.getSize())) {
            if (world.isTileEmpty(field) && world.getNonBlocking(field) instanceof Grass) {
                if (target == null || distance(position, field) < distance(position, target)) {
                    target = field;
                }
            }
        }

        if (target == null) {
            return;
        }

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



    //rabitEnergy(); Kaniners alder bestemmer hvor meget energi de har.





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
     * Joins the nearest rabbit burrow or digs one if none exists
     * @param world the world where the rabbit looks for a burrow
     */
    private void rabbitBurrow(World world) {
        if (burrow != null) {
            return;
        }

        Location position = world.getLocation(this);
        int nearestDistance = world.getSize();

        for (Object entity : world.getEntities().keySet()) {
            if (entity instanceof Burrow && !(entity instanceof WolfDen)) {
                Burrow existingBurrow = (Burrow) entity;
                int distanceToBurrow = distance(position, world.getLocation(existingBurrow));

                if (distanceToBurrow < nearestDistance) {
                    burrow = existingBurrow;
                    nearestDistance = distanceToBurrow;
                }
            }
        }

        if (burrow == null && !world.containsNonBlocking(position)) {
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
