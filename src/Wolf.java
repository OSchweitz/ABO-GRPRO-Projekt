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



    public void Growingup(DisplayInformation defaultDI1, DisplayInformation defaultDI2) {
        if(this.age <10) {
            this.defaultDI1 = defaultDI1;
        }
        
        if(this.age >=10) {
            this.defaultDI2 = defaultDI2;
        }
    }

   
    void Agecomesforusall(World world, int age) { //Overvej at sætte den ned i act sammen med HungerGrows.
        age = 0;
        for (int i = 0; i < 100; i++) {
            age++;
        }

        if(age == 100) {
            alive = false; 
            world.delete(this);
        }
    }
   
    void HungerGrows(World world, int hunger ) { //Tjek Age-metoden.
        hunger = 0;
        for (int i = 0; i < 40; i++) {
            hunger++;
        }

        if(hunger == 40) {
            alive = false; 
            world.delete(this);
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