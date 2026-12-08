package itumulator.world;

import itumulator.simulator.Actor;

public abstract class Animal implements Actor {
    @Override
    public abstract void act(World world);

    protected void die(World world) {
        world.delete(this);
    }
}