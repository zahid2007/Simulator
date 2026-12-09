package itumulator.world;

import itumulator.simulator.Actor;

public class Wolf extends Animal {

    /* true betyder flok A, false betyder flok B. */
    private boolean inPackA;

    @Override
    public void act(World world) {

    }

//spawnWolf();  Ulve kan placeres på kortet når input filerne beskriver dette

//wolfAge(); Ulve kan dø, hvilket resulterer I at de fjernes fra verdenen

//wolfHunt();  Ulve jager andre dyr og spiser dem for at opnå energi.

//Howl(); Ulve er et flokdyr. De søger konstant mod andre ulve i flokken. Når inputfilen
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
