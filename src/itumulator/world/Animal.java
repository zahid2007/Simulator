package itumulator.world;

import itumulator.simulator.Actor;

public abstract class Animal implements Actor {

    private int energy;


    public Animal(World world){
        energy = 10;

    }

    private void layEgg(){

    }
    private int getEnergy(){
            return energy;
    }
    private void gainEnergy(int amount){
         energy = energy + amount;
    }
    private void useEnergy(int cost){
        energy = energy-cost;
    }

    private void eat(){
        gainEnergy(1);
    }

    @Override
    public abstract void act(World world);

    protected void die(World world) {
        world.delete(this);
    }
    //spawn ådsel
}
