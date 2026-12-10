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
        Location position = world.getLocation(this);
        Location target = howl(world);

        /* Bliver stående hvis der ikke er andre ulve */
        if (target == null) {
            return;
        }

        Location bestField = position;

        /* Finder det ledige nabofelt der bringer ulven tættest på målet */
        for (Location field : world.getEmptySurroundingTiles(position)) {
            if (distance(field, target) < distance(bestField, target)) {
                bestField = field;
            }
        }

        /* Flytter ulven hvis den kan komme tættere på */
        if (bestField != position) {
            world.move(this, bestField);
        }
    }

    @Override
    public void spawnAnimal(World world, Location location) {
        super.spawnAnimal(world, location);

        /* Leder efter en flok, når ulven er placeret */
        if (!hasPack) {
            howl(world);
        }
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

//wolfHole();  Ulve
    // /’bygger’ selv deres huler.

//killCommand();    Møder en ulv en ulv fra en anden flok, kæmper de mod
//hinanden



}
