import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Person implements Actor {
    boolean alive = true;
    Dog dog;
    private final Random r = new Random();

    @Override
    public void act(World world) {
        if(world.isNight()) {
            if(hasDog()) {
                world.delete(dog);
                dog = null;
            }

            alive = false;
            world.delete(this);

            return;
        }

        Location prevLocation = world.getLocation(this);
        tryToGetDog(world);

        Set<Location> neighbours = world.getEmptySurroundingTiles(prevLocation);
        List<Location> list = new ArrayList<>(neighbours);

        if(!list.isEmpty()) {
            Location nextLocation = list.get(r.nextInt(list.size()));
            world.move(this, nextLocation);

            if(hasDog()) {
                world.move(dog, prevLocation);
            }
        }
    }

    private void tryToGetDog(World world) {
        if(!hasDog() && r.nextDouble() < 0.25) {
            Set<Location> neighbours = world.getEmptySurroundingTiles(world.getLocation(this));

            if(!neighbours.isEmpty()) {
                List<Location> list = new ArrayList<>(neighbours);

                Location dogLocation = list.get(r.nextInt(list.size()));

                dog = new Dog(this);

                world.setTile(dogLocation, dog);
            }
        }
    }
    
    public boolean isAlive() {
        return alive;
    }

    public boolean hasDog() {
        return dog != null;
    }

    public void setDog(Dog dog) {
        this.dog = dog;
    }

    public Dog getDog() {
        return dog;
    }
}