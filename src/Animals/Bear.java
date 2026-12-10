package Animals;
import Plants.Bush;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;


public class Bear extends Animal implements DynamicDisplayInformationProvider {
    private final Random r = new Random();
    DisplayInformation defaultDI1 = new DisplayInformation(Color.orange, "bear-small");
    DisplayInformation defaultDI2 = new DisplayInformation(Color.orange, "bear");
    DisplayInformation defaultDI3 = new DisplayInformation(Color.orange, "bear-small-sleeping");
    DisplayInformation defaultDI4 = new DisplayInformation(Color.orange, "bear-sleeping");
    private boolean sleeping;
    int reproductionCooldown = 0;

    public Bear() {
        super(400, 200);
    }

    @Override
    public DisplayInformation getInformation() {
        if(sleeping) {
            return age < 20 ? defaultDI3 : defaultDI4;
        }
        return age < 20 ? defaultDI1 : defaultDI2;
    }
    
    //hunt linjerne håber dog at lortet virker, så en times lang tutorial på hvordan det måske kunne laves.
    private final Hunt hunt = new Hunt(Rabbit.class, Wolf.class, Carcass.class);
    private static final int HowHungry_beforeHunt = 100;
    private final Territory territory = new Territory(3);

    @Override
    public void act(World world) {
        if (!updateAge(world) || !updateHunger(world)) {
            return;
        }

        if(reproductionCooldown > 0) {
            reproductionCooldown--;
        }

        if(world.isNight()) {
            sleeping = true;
            return;
        }
        sleeping = false;

        territory.establish(world, this);

        eatBerries(world);
        reproduce(world);

        if(hunger >= HowHungry_beforeHunt) {
            Hunt.Outcome outcome = hunt.hunt(world, this, territory);

            if(outcome == Hunt.Outcome.Caught) {
                reduceHunger(100);
                return;
            }

            if(outcome == Hunt.Outcome.Moved || outcome == Hunt.Outcome.Killed) {
                return;
            }
        }

        territory.moveWithin(world, this, r);
    }

    @Override
    protected int getMeatAmount() {
        return age < 20 ? 2 : 3;
    }

    //Tyv stjålet fra Rabbit.
    void reproduce(World world) {
        //Aldersgrænse og de skal have spist nok inden da.
        if(age < 20 || hunger > 20 || reproductionCooldown > 0) {
            return;
        }
        
        Location currentLocation = world.getLocation(this);
        
        Set<Location> neighbours = world.getSurroundingTiles(currentLocation);
        
        for(Location location : neighbours) {
            Object object = world.getTile(location);
            
            if(object instanceof Bear partner) {
                
                if(partner.age >= 20 && partner.hunger <= 20 && partner.reproductionCooldown == 0) {
                    Set<Location> emptyTiles = world.getEmptySurroundingTiles(currentLocation);
                    List<Location> list = new ArrayList<>(emptyTiles);
                    
                    if(!list.isEmpty()) {
                        Location babyLocation = list.get(r.nextInt(list.size()));
                        Bear baby = new Bear();
                        
                        world.setTile(babyLocation, baby);
                        
                        hunger += 20;
                        partner.hunger += 20;
                        
                        reproductionCooldown = World.getTotalDayDuration();
                        partner.reproductionCooldown = World.getTotalDayDuration();
                    }
                    
                    return;
                }
            }
        }
    }
    
    private void eatBerries(World world) {
        if(hunger <= 0) {
            return;
        }

        Location currentLocation = world.getLocation(this);

        Object object = world.getNonBlocking(currentLocation);

        if(object instanceof Bush bush && bush.hasBerries()) {
            int energy = bush.eatBerry();
            hunger = Math.max(0, hunger - energy);
            return;
        }

        for(Location neighbour : world.getSurroundingTiles(currentLocation)) {
            if(!territory.contains(neighbour)) {
                continue;
            }

            object = world.getNonBlocking(neighbour);

            if(object instanceof Bush bush && bush.hasBerries()) {
                int energy = bush.eatBerry();
                hunger = Math.max(0, hunger - energy);
                return;
            }
        }
    }
}