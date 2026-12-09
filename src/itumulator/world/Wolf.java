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
        /* Flytter ulven til et ledigt nabofelt */
        Location position = world.getLocation(this);

        for (Location field : world.getEmptySurroundingTiles(position)) {
            world.move(this, field);
            return;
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

//wolfAge(); Ulve kan dø, hvilket resulterer I at de fjernes fra verdenen

//wolfHunt();  Ulve jager andre dyr og spiser dem for at opnå energi

    private void howl(World world) {
        Location position = world.getLocation(this);

        /* Tæller de nye felter i hver ring. */
        for (int radius = 1; radius < world.getSize(); radius++) {
            Set<Location> ring = world.getSurroundingTiles(position, radius);
            ring.removeAll(world.getSurroundingTiles(position, radius - 1));
            /* Tjekker hvert felt i ringen for en ulv. */
            for (Location field : ring) {
                Object onTile = world.getTile(field);

                if (onTile instanceof Wolf) {
                    Wolf otherWolf = (Wolf) onTile;

                    /* Tilslutter sig flokken og stopper søgningen. */
                    if (otherWolf.hasPack) {
                        joinPack(otherWolf.inPackA);
                        return;
                    }
                }
            }

        }
        /* Vælger tilfældigt flok A eller B, hvis søgningen ikke fandt en flok */
        joinPack(Math.random() < 0.5);
    }
//beskriver (på en enkelt linje) at der skal placeres flere ulve, bør disse automatisk være
//i samme flok

    /* Tildeler ulven en flok. */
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
