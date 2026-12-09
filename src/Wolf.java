import itumulator.executable.DisplayInformation;
import itumulator.simulator.Actor;
import itumulator.world.World;
import itumulator.world.Location;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Random;
import itumulator.executable.DynamicDisplayInformationProvider;


public class Wolf implements Actor, DynamicDisplayInformationProvider {

    private static final int MaxMembers = 8;
    int age;
    boolean alive = true;
    int hunger;
    private final Random r = new Random();
    Burrow wolfDen;
    private WolfPack pack;
    private int reproductionCooldown;
    private final Random random = new Random();
    DisplayInformation defaultDI1 = new DisplayInformation(Color.gray, "wolf-small");
    DisplayInformation defaultDI2 = new DisplayInformation(Color.gray, "wolf");

    @Override
    public DisplayInformation getInformation() {
        return age < 10 ? defaultDI1 : defaultDI2;
    }
    
    //hunt linjerne håber dog at lortet virker, så en times lang tutorial. på hvordan det måske kunne laves.
    private final Hunt hunt = new Hunt(Rabbit.class);
    private static final int HowHungry_beforeHunt = 10;
    private final Territory territory = new Territory(3);
     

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

        if (!Agecomesforusall(world) || !HungerGrows(world)) {
        return;
    }
        if(reproductionCooldown > 0) {
            reproductionCooldown--;
        }

        interactWithWolves(world);
        if(!alive || !world.contains(this)) {
            return;
        }
        buildOrJoinBurrow(world);
        reproduce(world);
        territory.establish(world, this);
        if(hunger < HowHungry_beforeHunt && seekPack(world)) {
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

        territory.moveWithin(world, this, r);
    }

        public static class WolfPack {
        private final List<Wolf> members = new ArrayList<>();

        public WolfPack(Wolf... wolves) {
            for(Wolf wolf : wolves) {
                addMember(wolf);
            }
        }

      public void addMember(Wolf wolf) {
         if(wolf != null && members.size() < MaxMembers && !members.contains(wolf)) {
                members.add(wolf);
                wolf.pack = this;
            }
        }

        public void removeMember(Wolf wolf) {
            members.remove(wolf);
        }

        public List<Wolf> getMembers() {
            return java.util.Collections.unmodifiableList(members);
        }

        public int size() {
            return members.size();
        }

        public boolean contains(Wolf wolf) {
            return members.contains(wolf);
        }
    }

    private void interactWithWolves(World world) {
        Location location = world.getLocation(this);
        for(Location neighbour : world.getSurroundingTiles(location)) {
            Object object = world.getTile(neighbour);
            if(object instanceof Wolf other && other.isAlive() && other != this) {
                if(getPack() != null && other.getPack() != null
                        && getPack() == other.getPack()) {
                    continue;
                }

                if(random.nextBoolean()) {
                    other.die(world);
                } else {
                    die(world);
                }
                return;
            }
        }
    }

    private void buildOrJoinBurrow(World world) {
        if(hasBurrow()) {
            return;
        }

        Location location = world.getLocation(this);
        Object current = world.getNonBlocking(location);
        if(current instanceof Burrow burrow && burrow.getPack() != null
                && (getPack() == null || burrow.getPack() == getPack())) {
            burrow.addWolf(this);
            return;
        }

        for(Location neighbour : world.getSurroundingTiles(location)) {
            Object object = world.getNonBlocking(neighbour);
            if(object instanceof Burrow burrow
                    && (burrow.getPack() == null || getPack() == null
                        || burrow.getPack() == getPack())) {
                burrow.addWolf(this);
                return;
            }
        }

        if(getPack() == null) {
            setPack(new WolfPack(this));
        }

        if(!world.containsNonBlocking(location) && random.nextDouble() < 0.1) {
            Burrow burrow = new Burrow();
            burrow.setPack(getPack());
            world.setTile(location, burrow);
            burrow.addWolf(this);
        }
    }

    private boolean seekPack(World world) {
        if(pack == null) {
            return false;
        }

        Location current = world.getLocation(this);
        Wolf nearest = null;
        int nearestDistance = Integer.MAX_VALUE;
        for(Wolf member : pack.getMembers()) {
            if(member != this && member.isAlive() && world.contains(member)) {
                Location memberLocation = world.getLocation(member);
                int distance = Math.max(
                        Math.abs(memberLocation.getX() - current.getX()),
                        Math.abs(memberLocation.getY() - current.getY()));
                if(distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = member;
                }
            }
        }

        if(nearest == null || nearestDistance <= 1) {
            return false;
        }

        Location target = world.getLocation(nearest);
        Location destination = null;
        int bestDistance = nearestDistance;
        for(Location neighbour : world.getEmptySurroundingTiles(current)) {
            int distance = Math.max(
                    Math.abs(neighbour.getX() - target.getX()),
                    Math.abs(neighbour.getY() - target.getY()));
            if(distance < bestDistance) {
                bestDistance = distance;
                destination = neighbour;
            }
        }
        if(destination == null) {
            return false;
        }
        world.move(this, destination);
        return true;
    }

    //"Lånt" fra Rabbit, dog tilpasset meget ifht. flok oprførsel.
    private void reproduce(World world) {
        if(age < 20 || hunger > 20 || reproductionCooldown > 0 || !hasBurrow()) {
            return;
        }

        Location location = world.getLocation(wolfDen);
        if(location == null) {
            return;
        }

        for(Wolf partner : wolfDen.getWolves()) {
            if(partner != this && partner.isAlive() && partner.age >= 20
                    && partner.hunger <= 20 && partner.reproductionCooldown == 0) {
                Set<Location> emptyTiles = world.getEmptySurroundingTiles(location);
                List<Location> destinations = new ArrayList<>(emptyTiles);
                if(!destinations.isEmpty()) {
                    Location babyLocation = destinations.get(random.nextInt(destinations.size()));
                    Wolf baby = new Wolf();
                    baby.setPack(getPack());
                    getPack().addMember(baby);
                    world.setTile(babyLocation, baby);
                    reproductionCooldown = World.getTotalDayDuration();
                    partner.reproductionCooldown = World.getTotalDayDuration();
                }
                return;
            }
        }
    }

    private void die(World world) {
        alive = false;
        if(wolfDen != null) {
            wolfDen.removeWolf(this);
        }
        if(pack != null) {
            pack.removeMember(this);
        }
        world.delete(this);
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean hasBurrow() {
        return wolfDen != null;
    }

    public void setBurrow(Burrow burrow) {
        this.wolfDen = burrow;
    }

    public Burrow getBurrow() {
        return wolfDen;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getAge() {
        return age;
    }

    public WolfPack getPack() {
        return pack;
    }

    public void setPack(WolfPack pack) {
        this.pack = pack;
        if(pack != null) {
            pack.addMember(this);
        }
    }

    public int getHunger() {
        return hunger;
    }
}