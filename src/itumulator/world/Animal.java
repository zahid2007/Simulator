package itumulator.world;

import itumulator.simulator.Actor;

public abstract class Animal implements Actor {

    private int energy;


    public Animal(){
        energy = 10;

    }

    protected void layEgg(){

    }
    protected int getEnergy(){
            return energy;
    }
    protected void gainEnergy(int amount){
         energy = energy + amount;
    }
    protected void useEnergy(int cost){
        energy = energy-cost;
    }

    protected void eat(){
        gainEnergy(1);
    }

    protected void spawnAnimal(){
        
    }

    @Override
    public abstract void act(World world);

    protected void die(World world) {
        world.delete(this);
    }
    //spawn ådsel
}
