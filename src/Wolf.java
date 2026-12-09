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
    Burrow wolfburrow;
    DisplayInformation defaultDI1 = new DisplayInformation(Color.gray, "wolf-small");
    DisplayInformation defaultDI2 = new DisplayInformation(Color.gray, "wolf");
    
    //hunt linjerne håber dog at lortet virker, så en times lang tutorial. på hvordan det måske kunne laves.
    private final Hunt hunt = new Hunt(Rabbit.class);
    private static final int HowHungry_beforeHunt = 10;



    public void Growingup(DisplayInformation defaultDI1, DisplayInformation defaultDI2) {
        if(this.age <10) {
            this.defaultDI1 = defaultDI1;
        }
        
        if(this.age >=10) {
            this.defaultDI2 = defaultDI2;
        }
    }

   
    private boolean Agecomesforusall(World world) { //Overvej at sætte den ned i act sammen med HungerGrows.
        age++;
    if (age >= 200) {
        alive = false;
        world.delete(this);
        return false;
    }
    return true;
    }
   
    private boolean HungerGrows(World world) { //Tjek Age-metoden.
        hunger++;

        if(hunger >= 40) {
            alive = false; 
            world.delete(this);
            return false;
        }
        return true;
    }

    @Override
    public void act(World world) {

        if (!Agecomesforusall(world) || !HungerGrows(world)) {
        return;
    }
        if(hunger >= HowHungry_beforeHunt) {
            Hunt.Outcome outcome = hunt.hunt(world, this);
            if(outcome == Hunt.Outcome.Caught) {
                hunger = 0;
                return;
            }
            if(outcome == Hunt.Outcome.Moved) {
                return;
            }
        }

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
        return wolfburrow != null;
    }

    public void setBurrow(Burrow burrow) {
        this.wolfburrow = burrow;
    }

    public Burrow getBurrow() {
        return wolfburrow;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getAge() {
        return age;
    } 
}