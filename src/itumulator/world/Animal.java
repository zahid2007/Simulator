package itumulator.world;

import itumulator.simulator.Actor;

import java.util.ArrayList;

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
        energy = energy - cost;
    }

    protected void eat(){
        gainEnergy(1);
    }

    /* Placerer dyret på det valgte felt. */
    public void spawnAnimal(World world, Location location) {
        world.setTile(location, this);
    }

    @Override
    public abstract void act(World world);

    protected void die(World world) {
        world.delete(this);
    }
    //spawn ådsel

    /* Beregner afstanden mellem to felter når dyret kan gå diagonalt */
    protected int distance(Location from, Location to) {
        int dx = Math.abs(to.getX() - from.getX());
        int dy = Math.abs(to.getY() - from.getY());
        return Math.max(dx, dy);
    }
}
