package itumulator.world;

import itumulator.simulator.Actor;

public abstract class Animal implements Actor {

    private int energy;

    protected Animal(){
        energy = 10;
    }

    @Override
    public abstract void act(World world);

    protected void die(World world) {
        world.delete(this);
    }
}
