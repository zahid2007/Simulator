package itumulator.world;

import itumulator.simulator.Actor;

public abstract class Animal implements Actor {

    private int energy;

    protected Animal(){
        energy = 10;
    }

    private void layEgg(){

    }
    private void getEnergy(int energy){
            this.energy = this.energy + energy;
    }

    private void eat(){
        getEnergy(1);
    }

    @Override
    public abstract void act(World world);

    protected void die(World world) {
        world.delete(this);
    }
    //spawn ådsel
}
