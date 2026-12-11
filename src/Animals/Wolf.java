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
//Konstruktor for ulven, der sætter dens max hunger og max age.
    public Wolf() {
        super(100, 150);
    }
//hvordan ulven ser ud, afhængigt af om den sover eller ej, og dens alder.
    @Override
    public DisplayInformation getInformation() {
        if(sleeping) {
            return age < 10 ? defaultDI3 : defaultDI4;
        }
        return age < 10 ? defaultDI1 : defaultDI2;
    }
    
    //Håber disse linjer virker, har tidligere haft problemer.
    private final Hunt hunt = new Hunt(Rabbit.class, Carcass.class);
    private static final int HUNGER_BEFORE_HUNT = 75;
    private final Territory territory = new Territory(3);
     
//blot hvordan den ældes og hvornår den skifter billede, alt efter alder.
    public void growingUp(DisplayInformation defaultDI1, DisplayInformation defaultDI2) {
        if(this.age <10) {
            this.defaultDI1 = defaultDI1;
        }
        
        if(this.age >=10) {
            this.defaultDI2 = defaultDI2;
        }
    }
//act metoden for ulven, der styre alt den gør, fra at sove, til at jage, til at bygge burrow og til at reproducere.
    @Override
    public void act(World world) {
//referere til updateAge og updateHunger metoderne i Animal, hvis de returnere false, så stopper vi act metoden.
        if (!updateAge(world) || !updateHunger(world)) {
        return;
    }
//tjek om ulven er i reproduktion cooldown, hvis ja, så reducerer vi den med 1.
        if(reproductionCooldown > 0) {
            reproductionCooldown--;
        }
//sover den?
        if(Sleep(world)) {
            return;
        }
//referere til Metoden af samme navn.
        WolvesInteracting(world);
        if(!alive || !world.contains(this)) {
            return;
        }
//Byg eller joing burrow, brug af metoden af samme navn.
        buildOrJoinBurrow(world);
//igen brug af metode med samme navn.        
        reproduce(world);
// Etabler et territory
        territory.establish(world, this);
//tjekker om ulven er sulten nok til at jage, og søg flokken, hvis den er sulten men ikke sulten nok til at jage.       
        if(hunger < HUNGER_BEFORE_HUNT && seekPack(world)) {
            return;
        }
//tjekker om ulven er sulten nok til at jage, hvis ja, så jager den. med de diverse outcomes, der kan ske, afhængigt af hvad der sker under jagten.
        if(hunger >= HUNGER_BEFORE_HUNT) {
            Hunt.Outcome outcome = hunt.hunt(world, this);
            if(outcome == Hunt.Outcome.Caught || outcome == Hunt.Outcome.Killed) {
                reduceHunger(75);
                return;
            }
            if(outcome == Hunt.Outcome.Moved) {
                return;
            }
        }

        territory.moveWithin(world, this, r);
    }

//sleep funktionen for wolf
    private boolean Sleep(World world) {
        if(world.isDay()) {
            if(!world.isOnTile(this)) {
                if(!hasBurrow()) {
                    return true;
                }
//Laver en arraylist med alle tomme naboer til burrowen, og flytter ulven til en tilfældig af dem. på exit
                Location denLocation = world.getLocation(wolfDen);
                List<Location> exits = new ArrayList<>(world.getEmptySurroundingTiles(denLocation));
                if(exits.isEmpty()) {
                    return true;
                }
//Hvis der er nogen tomme naboer, så flytter vi ulven til en tilfældig af dem, tjekker om dens sleeping er false. Returner true, så den kan sove.
                world.setTile(exits.get(r.nextInt(exits.size())), this);
                sleeping = false;
                return true;
            }
//Hvis ulven ikke sover, så returner vi false, så den kan fortsætte med at handle.
            sleeping = false;
            return false;
        }
//hvis den sover og ikke er har burrow så sæt den til at sove og returner true.
        if(!world.isOnTile(this)) {
            sleeping = true;
            return true;
        }
//hvis den sover og er på en burrow
        if(!hasBurrow()) {
            sleeping = true;
            return true;
        }

        Location current = world.getLocation(this);
        Location denLocation = world.getLocation(wolfDen);
        int currentDistance = distance(current, denLocation);
//hvis den er under 10 steps gammel, så skal den gå til burrowen og sove der, ellers skal den bare sove hvor den er.
        if(age < 10) {
            if(currentDistance <= 1) {
                world.remove(this);
                sleeping = true;
                return true;
            }
//Hvis den er mere end 1 step væk fra burrowen, så flytter vi den et step tættere på burrowen.
            moveOneStepToward(world, current, denLocation, true);
            return true;
        }
//Hvis den er under et step væk fra burrowen, så sætter vi den til at sove.
        if(currentDistance <= 1) {
            sleeping = true;
            return true;
        }

        moveOneStepToward(world, current, denLocation, false);
        sleeping = false;
        return true;
    }
//finder der hvor ulven døde, 
    @Override
    protected Location getDeathLocation(World world) {
        if(world.isOnTile(this)) {
            return world.getLocation(this);
        }
        return wolfDen == null ? null : world.getLocation(wolfDen);
    }
//mængden af kød ulven giver, afhænger af dens alder.
    @Override
    protected int getMeatAmount() {
        return age < 10 ? 1 : 2;
    }

    private void moveOneStepToward(World world, Location current, Location denLocation, boolean allowDenTile) {
        List<Location> destinations = new ArrayList<>();
        int bestDistance = distance(current, denLocation);
//Tjekker alle tomme naboer, og finder den der er tættest på burrowen.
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
//Hvis der er nogen destinationer, så flytter vi ulven til en tilfældig af dem.
        if(!destinations.isEmpty()) {
            world.move(this, destinations.get(r.nextInt(destinations.size())));
        }
    }
//tjekker afstanden mellem to lokationer, og returnerer den største forskel i x eller y koordinater.
    private int distance(Location first, Location second) {
        return Math.max(
                Math.abs(first.getX() - second.getX()),
                Math.abs(first.getY() - second.getY()));
    }

    public static class WolfPack {
        private final List<Wolf> members = new ArrayList<>();
//Første instans af WolfPack, tilføjer ulve til packen.
        public WolfPack(Wolf... wolves) {
            for(Wolf wolf : wolves) {
                addMember(wolf);
            }
        }
//Tilføj ulv til pack, hvis den ikke allerede er medlem.
      public void addMember(Wolf wolf) {
         if(wolf != null && !members.contains(wolf)) {
                members.add(wolf);
                wolf.pack = this;
            }
        }
//fjern ulv fra pack.
        public void removeMember(Wolf wolf) {
            if(members.remove(wolf)) {
                wolf.pack = null;
            }
        }
//returner en uforanderlig liste af medlemmer.
        public List<Wolf> getMembers() {
            return java.util.Collections.unmodifiableList(members);
        }
//returner størrelsen af packen.
        public int size() {
            return members.size();
        }
//Tjek om ulven er medlem af packen.
        public boolean contains(Wolf wolf) {
            return members.contains(wolf);
        }
    }
//en metode der tjekker om ulven er i nærheden af en anden ulv, hvis de er fra forskellige packs, så dør en af dem.
    private void WolvesInteracting(World world) {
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
//Join et burrow, hvis det er muligt. Hvis burrowen allerede har en pack, så joiner ulven den.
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
//dejligt simpelt, tjek om ulven har en burrow, hvis ikke, tjek om der er en i nærheden, hvis ikke, lav en ny burrow.
//ekstremt irriterende at lave.
    private void buildOrJoinBurrow(World world) {
        if(hasBurrow()) {
            return;
        }
//tjek om ulven er på en burrow, og om den kan join den.
        Location location = world.getLocation(this);
        Object current = world.getNonBlocking(location);
        if(current instanceof Burrow burrow) {
            if(joinBurrow(burrow)) {
                return;
            }
        }
//tjek om der er en burrow i nærheden, og om ulven kan join den.
        for(Location neighbour : world.getSurroundingTiles(location)) {
            Object object = world.getNonBlocking(neighbour);
            if(object instanceof Burrow burrow) {
                if(joinBurrow(burrow)) {
                    return;
                }
            }
        }
//tjek om ulven har en pack.
        if(getPack() == null) {
            setPack(new WolfPack(this));
        }
//tjek om der er en burrow i nærheden, hvis ikke, lav en ny burrow.
        if(!world.containsNonBlocking(location) && r.nextDouble() < BURROW_CHANCE) {
            Burrow burrow = new Burrow();
            burrow.setPack(getPack());
            world.setTile(location, burrow);
            burrow.addWolf(this);
        }
    }
//Du gætter aldrig hvad den her gør!!!
    private boolean seekPack(World world) {
        if(pack == null) {
            return false;
        }
//Find den nærmeste ulv i flokken, og bevæg dig mod den. 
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
//Hvis der ikke er nogen ulve i flokken, eller hvis den nærmeste ulv er for tæt på, så gør vi ingenting.
        if(nearest == null || nearestDistance <= 1) {
            return false;
        }
//Find den nærmeste tomme tile, der er tættest på den nærmeste ulv, og bevæg dig derhen.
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
//samme format som i Rabbit, dog Ulve.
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