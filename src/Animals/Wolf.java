package Animals;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;


public class Wolf extends Animal implements DynamicDisplayInformationProvider {
    private final Random r = new Random();
    Burrow wolfDen;
    private WolfPack pack;
    private int reproductionCooldown;
    private boolean sleeping;
    private static final double BURROW_CHANCE = 0.25;

    DisplayInformation defaultDI1 = new DisplayInformation(Color.gray, "wolf-small");
    DisplayInformation defaultDI2 = new DisplayInformation(Color.gray, "wolf");
    DisplayInformation defaultDI3 = new DisplayInformation(Color.gray, "wolf-small-sleeping");
    DisplayInformation defaultDI4 = new DisplayInformation(Color.gray, "wolf-sleeping");

    public Wolf() {
        super(100, 150);
    }

    @Override
    public DisplayInformation getInformation() {
        if(sleeping) {
            return age < 10 ? defaultDI3 : defaultDI4;
        }
        return age < 10 ? defaultDI1 : defaultDI2;
    }
    
    //hunt linjerne håber dog at lortet virker, så en times lang tutorial. på hvordan det måske kunne laves.
    private final Hunt hunt = new Hunt(Rabbit.class, Carcass.class);
    private static final int HUNGER_BEFORE_HUNT = 75;
    private final Territory territory = new Territory(3);
     

    public void growingUp(DisplayInformation defaultDI1, DisplayInformation defaultDI2) {
        if(this.age <10) {
            this.defaultDI1 = defaultDI1;
        }
        
        if(this.age >=10) {
            this.defaultDI2 = defaultDI2;
        }
    }

    @Override
    public void act(World world) {

        if (!updateAge(world) || !updateHunger(world)) {
        return;
    }
        if(reproductionCooldown > 0) {
            reproductionCooldown--;
        }

        if(handleSleep(world)) {
            return;
        }

        interactWithWolves(world);
        if(!alive || !world.contains(this)) {
            return;
        }
        buildOrJoinBurrow(world);
        reproduce(world);
        territory.establish(world, this);
        if(hunger < HUNGER_BEFORE_HUNT && seekPack(world)) {
            return;
        }
        if(hunger >= HUNGER_BEFORE_HUNT) {
            Hunt.Outcome outcome = hunt.hunt(world, this);
            if(outcome == Hunt.Outcome.Caught) {
                reduceHunger(75);
                return;
            }
            if(outcome == Hunt.Outcome.Moved || outcome == Hunt.Outcome.Killed) {
                return;
            }
        }

        territory.moveWithin(world, this, r);
    }

    private boolean handleSleep(World world) {
        if(world.isDay()) {
            if(!world.isOnTile(this)) {
                if(!hasBurrow()) {
                    return true;
                }

                Location denLocation = world.getLocation(wolfDen);
                List<Location> exits = new ArrayList<>(world.getEmptySurroundingTiles(denLocation));
                if(exits.isEmpty()) {
                    return true;
                }

                world.setTile(exits.get(r.nextInt(exits.size())), this);
                sleeping = false;
                return true;
            }

            sleeping = false;
            return false;
        }

        if(!world.isOnTile(this)) {
            sleeping = true;
            return true;
        }

        if(!hasBurrow()) {
            sleeping = true;
            return true;
        }

        Location current = world.getLocation(this);
        Location denLocation = world.getLocation(wolfDen);
        int currentDistance = distance(current, denLocation);

        if(age < 10) {
            if(currentDistance <= 1) {
                world.remove(this);
                sleeping = true;
                return true;
            }

            moveOneStepToward(world, current, denLocation, true);
            return true;
        }

        if(currentDistance <= 1) {
            sleeping = true;
            return true;
        }

        moveOneStepToward(world, current, denLocation, false);
        sleeping = false;
        return true;
    }

    @Override
    protected Location getDeathLocation(World world) {
        if(world.isOnTile(this)) {
            return world.getLocation(this);
        }
        return wolfDen == null ? null : world.getLocation(wolfDen);
    }

    @Override
    protected int getMeatAmount() {
        return age < 10 ? 1 : 2;
    }

    private void moveOneStepToward(World world, Location current, Location denLocation, boolean allowDenTile) {
        List<Location> destinations = new ArrayList<>();
        int bestDistance = distance(current, denLocation);

        for(Location location : world.getEmptySurroundingTiles(current)) {
            int candidateDistance = distance(location, denLocation);
            if(candidateDistance < bestDistance && (allowDenTile || candidateDistance > 0)) {
                bestDistance = candidateDistance;
                destinations.clear();
                destinations.add(location);
            } else if(candidateDistance == bestDistance
                    && candidateDistance < distance(current, denLocation)
                    && (allowDenTile || candidateDistance > 0)) {
                destinations.add(location);
            }
        }

        if(!destinations.isEmpty()) {
            world.move(this, destinations.get(r.nextInt(destinations.size())));
        }
    }

    private int distance(Location first, Location second) {
        return Math.max(
                Math.abs(first.getX() - second.getX()),
                Math.abs(first.getY() - second.getY()));
    }

    public static class WolfPack {
        private final List<Wolf> members = new ArrayList<>();

        public WolfPack(Wolf... wolves) {
            for(Wolf wolf : wolves) {
                addMember(wolf);
            }
        }

      public void addMember(Wolf wolf) {
         if(wolf != null && !members.contains(wolf)) {
                members.add(wolf);
                wolf.pack = this;
            }
        }

        public void removeMember(Wolf wolf) {
            if(members.remove(wolf)) {
                wolf.pack = null;
            }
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
                if(getPack() == other.getPack()) {
                    continue;
                }

                if(r.nextBoolean()) {
                    other.die(world);
                } else {
                    die(world);
                }
                return;
            }
        }
    }

    private boolean joinBurrow(Burrow burrow) {
        if(burrow.getPack() != null) {
            if(getPack() == null) {
                setPack(burrow.getPack());
            }

            if(getPack() != burrow.getPack()) {
                return false;
            }
        } else {
            if(getPack() == null) {
                setPack(new WolfPack(this));
            }

            burrow.setPack(getPack());
        }

        return burrow.addWolf(this);
    }

    private void buildOrJoinBurrow(World world) {
        if(hasBurrow()) {
            return;
        }

        Location location = world.getLocation(this);
        Object current = world.getNonBlocking(location);
        if(current instanceof Burrow burrow) {
            if(joinBurrow(burrow)) {
                return;
            }
        }

        for(Location neighbour : world.getSurroundingTiles(location)) {
            Object object = world.getNonBlocking(neighbour);
            if(object instanceof Burrow burrow) {
                if(joinBurrow(burrow)) {
                    return;
                }
            }
        }

        if(getPack() == null) {
            setPack(new WolfPack(this));
        }

        if(!world.containsNonBlocking(location) && r.nextDouble() < BURROW_CHANCE) {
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
        if(age < 20 || hunger > 20 || reproductionCooldown > 0 || !hasBurrow() || getPack() == null) {
            return;
        }

        Location location = world.getLocation(wolfDen);

        for(Wolf partner : wolfDen.getWolves()) {
            if(partner == this || !partner.isAlive() || partner.getPack() != getPack()
            || partner.age < 20
            || partner.hunger > 20 || partner.reproductionCooldown > 0) {
                continue;
            }

            Set<Location> emptyTiles = world.getEmptySurroundingTiles(location);
            List<Location> destinations = new ArrayList<>(emptyTiles);

            if(!destinations.isEmpty()) {
                Location babyLocation = destinations.get(r.nextInt(destinations.size()));
                Wolf baby = new Wolf();
                baby.setPack(getPack());
                
                world.setTile(babyLocation, baby);

                reproductionCooldown = World.getTotalDayDuration();
                partner.reproductionCooldown = World.getTotalDayDuration();
            }

            return;
        }
    }

    @Override
    protected void onDeath(World world) {
        if(wolfDen != null) {
            wolfDen.removeWolf(this);
            wolfDen = null;
        }

        if(pack != null) {
            pack.removeMember(this);
        }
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

    public WolfPack getPack() {
        return pack;
    }

    public void setPack(WolfPack pack) {
        this.pack = pack;
        if(pack != null) {
            pack.addMember(this);
        }
    }
}