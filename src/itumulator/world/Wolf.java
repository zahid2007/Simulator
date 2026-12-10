package itumulator.world;

import itumulator.simulator.Actor;

import java.util.Set;

public class Wolf extends Animal {

    /* true betyder flok A, false betyder flok B */
    private boolean inPackA;

    /* Om ulven har fået tildelt en flok */
    private boolean hasPack;

    @Override
    public void act(World world) {
        /* Springer turen over hvis ulven er blevet fjernet */
        if (!world.contains(this)) {
            return;
        }

        Location position = world.getLocation(this);

        if (killCommand(world, position)) {
            return;
        }

        Location target = howl(world);
        if (target == null) {
            return;
        }

        Location bestField = position;

        /* Finder et ledigt nabofelt tættere på målet */
        for (Location field : world.getEmptySurroundingTiles(position)) {
            if (distance(field, target) < distance(bestField, target)) {
                bestField = field;
            }
        }

        if (bestField != position) {
            world.move(this, bestField);
            killCommand(world, bestField);
        }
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



//wolfAge(); Ulve kan dø hvilket resulterer I at de fjernes fra verdenen

//wolfHunt();  Ulve jager andre dyr og spiser dem for at opnå energi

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
//wolfEgg();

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




}
