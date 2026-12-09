package itumulator.world;

import itumulator.simulator.Actor;

import java.util.Set;

public class Wolf extends Animal {

    /* true betyder flok A, false betyder flok B. */
    private boolean inPackA;

    /* Om ulven har fået tildelt en flok. */
    private boolean hasPack;

    @Override
    public void act(World world) {

    }

    @Override
    public void spawnAnimal(World world, Location location) {
        super.spawnAnimal(world, location);

        /* Leder efter en flok, når ulven er placeret. */
        if (!hasPack) {
            howl(world);
        }
    }

//wolfAge(); Ulve kan dø, hvilket resulterer I at de fjernes fra verdenen

//wolfHunt();  Ulve jager andre dyr og spiser dem for at opnå energi.

    private void howl(World world) {
        /* Finder ulven og tæller felterne i den første ring. */
        Location position = world.getLocation(this);
        /* Tæller kun de nye felter i anden ring. */
        Set<Location> ring = world.getSurroundingTiles(position, 2);
        ring.removeAll(world.getSurroundingTiles(position, 1));
        System.out.println(ring.size());
    }
//beskriver (på en enkelt linje) at der skal placeres flere ulve, bør disse automatisk være
//i samme flok

    /* Tildeler ulven en flok. */
    public void joinPack(boolean inPackA) {
        this.inPackA = inPackA;
    }
//wolfEgg();

//wolfHole();  Ulve
    // /’bygger’ selv deres huler.

//killCommand();    Møder en ulv en ulv fra en anden flok, kæmper de mod
//hinanden



}
