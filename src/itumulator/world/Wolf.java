package itumulator.world;

import itumulator.simulator.Actor;

import java.util.ArrayList;
import java.util.Set;

public class Wolf extends Animal {

    /* True means pack A and false means pack B */
    private boolean inPackA;

    /* Tracks whether the wolf has been assigned to a pack */
    private boolean hasPack;

    /**
     * Handles energy combat hunting reproduction and movement for one simulation step
     * @param world the world where the wolf acts
     */
    @Override
    public void act(World world) {
        if (!world.contains(this)) {
            return;
        }

        Location position = world.getLocation(this);

        useEnergy(1);

        if (killCommand(world, position)) {
            if (world.contains(this) && getEnergy() <= 0) {
                die(world);
            }
            return;
        }

        boolean hunted = false;
        if (getEnergy() <= 5) {
            hunted = wolfHunt(world);
        }

        if (getEnergy() <= 0) {
            die(world);
            return;
        }

        if (hunted) {
            return;
        }

        if (killCommand(world, position)) {
            return;
        }

        if (wolfHunt(world)) {
            return;
        }

        Location target = null;

        if (world.isNight()) {
            wolfEgg(world);
            target = findDen(world);

            /* Stays near the den during the night */
            if (target != null && distance(position, target) <= 1) {
                return;
            }
        }

        if (world.isDay() && getEnergy() <= 5) {
            target = findNearestRabbit(world, position);
        }

        if (target == null) {
            target = howl(world);
        }

        ArrayList<Location> freeFields =
                new ArrayList<>(world.getEmptySurroundingTiles(position));

        if (freeFields.isEmpty()) {
            return;
        }

        Location bestField = position;

        if (target != null) {
            for (Location field : freeFields) {
                if (distance(field, target) < distance(bestField, target)) {
                    bestField = field;
                }
            }
        }

        /* Takes a random step if no free tile is closer */
        if (bestField == position) {
            int index = (int) (Math.random() * freeFields.size());
            bestField = freeFields.get(index);
        }

        world.move(this, bestField);
        killCommand(world, bestField);
    }

    /**
     * Places the wolf and handles pack assignment and den construction
     * @param world the world where the wolf is placed
     * @param location the selected starting tile
     */
    @Override
    public void spawnAnimal(World world, Location location) {
        super.spawnAnimal(world, location);

        /* Finds a pack if the wolf has not been assigned to one */
        if (!hasPack) {
            howl(world);
        }

        /* Attempts to build a den after the wolf has been placed */
        wolfDen(world);
    }

    /**
     * Eats from a nearby carcass or kills a neighboring rabbit
     * @param world the world where the wolf hunts
     * @return true if the wolf ate meat or killed a rabbit
     */
    private boolean wolfHunt(World world) {
        Location position = world.getLocation(this);
        Set<Location> fields = world.getSurroundingTiles(position);
        fields.add(position);

        for (Location field : fields) {
            Object onTile = world.getNonBlocking(field);
            if (onTile instanceof Carcass) {
                Carcass carcass = (Carcass) onTile;
                int eaten = carcass.eatMeat(world, 1);
                gainEnergy(eaten * 3);
                return eaten > 0;
            }
        }

        for (Location field : fields) {
            Object onTile = world.getTile(field);
            if (onTile instanceof Rabbit) {
                Rabbit rabbit = (Rabbit) onTile;
                rabbit.die(world);
                return true;
            }
        }

        return false;
    }

    /**
     * Finds the nearest other wolf and assigns a pack if needed
     * @param world the world where the wolf searches
     * @return the location of the nearest other wolf or null if none is found
     */
    private Location howl(World world) {
        Location position = world.getLocation(this);

        /* Searches one ring at a time around the current position */
        for (int radius = 1; radius < world.getSize(); radius++) {
            Set<Location> ring = world.getSurroundingTiles(position, radius);
            ring.removeAll(world.getSurroundingTiles(position, radius - 1));

            /* Searches the tiles in the current ring for another wolf */
            for (Location field : ring) {
                Object onTile = world.getTile(field);

                if (onTile instanceof Wolf) {
                    Wolf otherWolf = (Wolf) onTile;

                    /* Joins the other wolf pack if no pack has been assigned */
                    if (!hasPack) {
                        joinPack(otherWolf.inPackA);
                    }

                    return field;
                }
            }
        }

        /* Chooses a random pack if the wolf is alone and has no pack */
        if (!hasPack) {
            joinPack(Math.random() < 0.5);
        }

        return null;
    }

    /* Wolves placed from one input line are assigned to the same pack */

    /**
     * Assigns the wolf to a pack
     * @param inPackA true for pack A or false for pack B
     */
    public void joinPack(boolean inPackA) {
        this.inPackA = inPackA;
        hasPack = true;
        System.out.println("Flok A: " + this.inPackA);
    }

    /**
     * Spawns a pup in a free neighboring den belonging to the same pack
     * @param world the world where the pup is placed
     */
    private void wolfEgg(World world) {
        Location position = world.getLocation(this);

        for (Location field : world.getEmptySurroundingTiles(position)) {
            Object onTile = world.getNonBlocking(field);
            if (onTile instanceof WolfDen) {
                WolfDen den = (WolfDen) onTile;
                if (den.isInPackA() == inPackA) {
                    Wolf pup = new Wolf();
                    pup.joinPack(inPackA);
                    spawnEgg(world, field, pup);
                    return;
                }
            }
        }
    }

    /**
     * Builds a den under the wolf if its pack has no den and the tile has room
     * @param world the world where the wolf can build a den
     */
    private void wolfDen(World world) {
        for (Object entity : world.getEntities().keySet()) {
            if (entity instanceof WolfDen) {
                WolfDen den = (WolfDen) entity;
                if (den.isInPackA() == inPackA) {
                    return;
                }
            }
        }

        Location position = world.getLocation(this);
        if (!world.containsNonBlocking(position)) {
            world.setTile(position, new WolfDen(inPackA));
        }
    }

    /**
     * Finds the den belonging to this wolf's pack
     * @param world the world to search
     * @return the den location or null if the pack has no den
     */
    private Location findDen(World world) {
        for (Object entity : world.getEntities().keySet()) {
            if (entity instanceof WolfDen) {
                WolfDen den = (WolfDen) entity;
                if (den.isInPackA() == inPackA) {
                    return world.getLocation(den);
                }
            }
        }

        return null;
    }

    /**
     * Resolves a fight with a neighboring rival and randomly chooses which wolf dies
     * @param world the world where the wolves fight
     * @param position the current position of the wolf
     * @return true if a fight took place
     */
    private boolean killCommand(World world, Location position) {
        for (Location field : world.getSurroundingTiles(position)) {
            Object onTile = world.getTile(field);

            if (onTile instanceof Wolf) {
                Wolf otherWolf = (Wolf) onTile;

                if (inPackA != otherWolf.inPackA) {
                    if (Math.random() < 0.5) {
                        otherWolf.die(world);
                    } else {
                        die(world);
                    }
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Finds the nearest rabbit on the map
     * @param world the world where the wolf hunts
     * @param position the current position of the wolf
     * @return the rabbit location or null if no rabbit is on the map
     */
    private Location findNearestRabbit(World world, Location position) {
        Location nearest = null;

        for (Object entity : world.getEntities().keySet()) {
            if (entity instanceof Rabbit && world.isOnTile(entity)) {
                Location field = world.getLocation(entity);
                if (nearest == null || distance(position, field) < distance(position, nearest)) {
                    nearest = field;
                }
            }
        }

        return nearest;
    }

    /**
     * Returns the amount of meat the wolf leaves on death
     * @return fifteen units of meat
     */
    @Override
    protected int getMeatAmount() {
        return 15;
    }
}