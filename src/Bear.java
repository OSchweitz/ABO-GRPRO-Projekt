import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.simulator.Actor;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;


public class Bear implements Actor, DynamicDisplayInformationProvider {
    int age;
    boolean alive = true;
    int hunger;
    private final Random r = new Random();
    DisplayInformation defaultDI1 = new DisplayInformation(Color.orange, "bear-small");
    DisplayInformation defaultDI2 = new DisplayInformation(Color.orange, "bear");
    DisplayInformation defaultDI3 = new DisplayInformation(Color.orange, "bear-small-sleeping");
    int reproductionCooldown = 0;


    @Override
    public DisplayInformation getInformation() {
        return age < 20 ? defaultDI1 : defaultDI2;
    }
    
    //hunt linjerne håber dog at lortet virker, så en times lang tutorial på hvordan det måske kunne laves.
    private final Hunt hunt = new Hunt(Rabbit.class);
    private static final int HowHungry_beforeHunt = 10;
    private final Territory territory = new Territory(3);

    private boolean Agecomesforusall(World world) { //Overvej at sætte den ned i act sammen med HungerGrows.
        age++;
    if (age >= 200) {
        die(world);
        return false;
    }
    return true;
    }
   
    private boolean HungerGrows(World world) { //Tjek Age-metoden.
        hunger++;

        if(hunger >= 40) {
            die(world);
            return false;
        }
        return true;
    }

    @Override
    public void act(World world) {
        age++;
        hunger++;

        if (!Agecomesforusall(world) || !HungerGrows(world)) {
        return;
        }

        territory.establish(world, this);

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

        territory.moveWithin(world, this, r);
    }
        private void die(World world) {
        alive = false;
        world.delete(this);
    }
    //Tyv stjålet fra Rabbit.
     void reproduce(World world) {
        //Aldersgrænse og de skal have spist nok inden da.
        if(age < 10 || hunger < 50 || reproductionCooldown > 0) {
            return;
        }

        Location currentLocation = world.getLocation(this);

        Set<Location> neighbours = world.getSurroundingTiles(currentLocation);
        
        for(Location location : neighbours) {
            Object object = world.getTile(location);

            if(object instanceof Rabbit partner) {

                if(partner.age >= 10 && partner.hunger >= 50 && partner.reproductionCooldown == 0) {
                    Set<Location> emptyTiles = world.getEmptySurroundingTiles(currentLocation);
                    List<Location> list = new ArrayList<>(emptyTiles);

                    if(!list.isEmpty()) {
                        Location babyLocation = list.get(r.nextInt(list.size()));
                        Rabbit baby = new Rabbit();

                        world.setTile(babyLocation, baby);

                        hunger -= 20;
                        partner.hunger -= 20;

                        reproductionCooldown = World.getTotalDayDuration();
                        partner.reproductionCooldown = World.getTotalDayDuration();
                    }

                    return;
                }
            }
        }
    }
}