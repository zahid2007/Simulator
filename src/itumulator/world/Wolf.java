package itumulator.world;

import itumulator.simulator.Actor;

import java.util.ArrayList;
import java.util.Set;

public class Wolf extends Animal {

    /* true betyder flok A, false betyder flok B */
    private boolean inPackA;

    /* Om ulven har fået tildelt en flok */
    private boolean hasPack;

    /**
     * Handles combat reproduction and movement for one simulation step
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

    @Override
    public void spawnAnimal(World world, Location location) {
        super.spawnAnimal(world, location);

        /* Finder en flok hvis ulven ikke har en*/
        if (!hasPack) {
            howl(world);
        }

        /* Bygger hulen efter ulven er placeret */
        wolfDen(world);
    }



    /**
     * Eats from a nearby carcass or kills a neighboring rabbit
     * @param world the world where the wolf hunts
     * @return true if the wolf ate or killed a rabbit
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
                gainEnergy(eaten *3);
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

    private Location howl(World world) {
        Location position = world.getLocation(this);

        /* Søger én ring ad gangen fra ulvens position */
        for (int radius = 1; radius < world.getSize(); radius++) {
            Set<Location> ring = world.getSurroundingTiles(position, radius);
            ring.removeAll(world.getSurroundingTiles(position, radius - 1));

            /* Leder efter en ulv på felterne i ringen */
            for (Location field : ring) {
                Object onTile = world.getTile(field);

                if (onTile instanceof Wolf) {
                    Wolf otherWolf = (Wolf) onTile;

                    /* Overtager kun flokken hvis ulven endnu ingen har */
                    if (!hasPack) {
                        joinPack(otherWolf.inPackA);
                    }

                    return field;
                }
            }
        }

        /* Vælger en tilfældig flok hvis ulven er alene og mangler en flok */
        if (!hasPack) {
            joinPack(Math.random() < 0.5);
        }

        return null;
    }
//beskriver (på en enkelt linje) at der skal placeres flere ulve, bør disse automatisk være
//i samme flok

    /* Tildeler ulven en flok */
    public void joinPack(boolean inPackA) {
        this.inPackA = inPackA;
        hasPack = true;
        System.out.println("Flok A: " + this.inPackA);
    }
    /**
     * Spawns a pup in a nearby den belonging to this wolf's pack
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

    /* Afgør kampen mellem to ulve fra forskellige flokke */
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
    // Ulven efterlader 15 kød
    @Override
    protected int getMeatAmount() {
        return 15;
    }

}
