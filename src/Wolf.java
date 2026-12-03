import itumulator.executable.DisplayInformation;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Wolf implements Actor {
    int age;
    boolean alive = true;
    int hunger;
    private final Random r = new Random();

    public void Growingup() {

    
         if(this.age <10) {
            DisplayInformation defaultDI1 = new DisplayInformation(Color.gray, "wolf-small.png");
                }   if(this.age >=10) {
                DisplayInformation defaultDI = new DisplayInformation(Color.gray, "wolf.png");
            }
    }

    public void hungryhungryhippos() {
        if(world.time.getTime() % 5 == 0) {
            hunger++;
        }
    }

    @Override
    public void act(World world) {
        Location prevLocation = world.getLocation(this);

        Set<Location> neighbours = world.getEmptySurroundingTiles(prevLocation);
        List<Location> list = new ArrayList<>(neighbours);

        if(!list.isEmpty()) {
            Location nextLocation = list.get(r.nextInt(list.size()));
            world.move(this, nextLocation);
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