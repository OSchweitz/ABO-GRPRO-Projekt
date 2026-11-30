import itumulator.executable.DisplayInformation;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Rabbit implements Actor {
    int age;
    boolean alive = true;
    Burrow burrow;
    private final Random r = new Random();

    public DisplayInformation defaultDI = new DisplayInformation(Color.pink, "resources\\images\\rabbit-small.png");

    @Override
    public void act(World world) {
        if(world.isNight()) {
            seekBurrow(world);
        } else {
            Location prevLocation = world.getLocation(this);
            tryToDigBurrow(world);

            Set<Location> neighbours = world.getEmptySurroundingTiles(prevLocation);
            List<Location> list = new ArrayList<>(neighbours);

            if(!list.isEmpty()) {
                Location nextLocation = list.get(r.nextInt(list.size()));
                world.move(this, nextLocation);
            }
        }
    }

    private void tryToDigBurrow(World world) {
        if(!hasBurrow() && r.nextDouble() < 0.25) {
            Location burrowLocation = world.getLocation(this);

            burrow = new Burrow();
            setBurrow(burrow);

            world.setTile(burrowLocation, burrow);
        }
    }

    private void seekBurrow(World world) {
        if (hasBurrow()) {
            int rabbitX = world.getLocation(this).getX();
            int rabbitY = world.getLocation(this).getY();
            int burrowX = world.getLocation(burrow).getX();
            int burrowY = world.getLocation(burrow).getY();

            if (rabbitX < burrowX) {
                rabbitX++;
            } else if (rabbitX > burrowX) {
                rabbitX--;
            }
            if (rabbitY < burrowY) {
                rabbitY++;
            } else if (rabbitY > burrowY) {
                rabbitY--;
            }
            Location newLocation = new Location(rabbitX, rabbitY);

            world.move(this, newLocation);
        }
    }
    
    public boolean isAlive() {
        return alive;
    }

    public boolean hasBurrow() {
        return burrow != null;
    }

    public void setBurrow(Burrow burrow) {
        this.burrow = burrow;
    }

    public Burrow getBurrow() {
        return burrow;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getAge() {
        return age;
    }
}