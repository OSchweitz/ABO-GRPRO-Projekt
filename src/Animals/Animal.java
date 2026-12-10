package Animals;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

public abstract class Animal implements Actor, Edible {
    protected int age = 0;
    protected int hunger = 0;
    protected boolean alive = true;

    protected final int maxAge;
    protected final int maxHunger;

    protected Animal(int maxAge, int maxHunger) {
        this.maxAge = maxAge;
        this.maxHunger = maxHunger;
    }

    protected boolean updateAge(World world) {
        age++;

        if(age >= maxAge) {
            die(world);
            return false;
        }

        return true;
    }

    protected boolean updateHunger(World world) {
        hunger++;

        if(hunger >= maxHunger) {
            die(world);
            return false;
        }

        return true;
    }

    protected void reduceHunger(int amount) {
        hunger = Math.max(0, hunger - amount);
    }

    protected void increaseHunger(int amount) {
        hunger = Math.min(maxHunger, hunger + amount);
    }

    protected void die(World world) {
        if(!alive) {
            return;
        }

        Location deathLocation = getDeathLocation(world);
        alive = false;
        onDeath(world);
        world.delete(this);

        if(deathLocation != null) {
            world.setTile(deathLocation, new Carcass(getMeatAmount()));
        }
    }

    protected Location getDeathLocation(World world) {
        return world.isOnTile(this) ? world.getLocation(this) : null;
    }

    protected int getMeatAmount() {
        return 1;
    }

    protected void onDeath(World world) {
        
    }

    @Override
    public void onEaten(World world) {
        die(world);
    }

    public boolean isAlive() {
        return alive;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getHunger() {
        return hunger;
    }

    public void setHunger(int hunger) {
        this.hunger = hunger;
    }
}