package Animals;
import Plants.Grass;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Rabbit extends Animal implements DynamicDisplayInformationProvider {
    int energy = 100;
    int reproductionCooldown = 0;
    Burrow burrow;
    private final Random r = new Random();
    private static final double BURROW_CHANCE = 0.25;

    public DisplayInformation defaultDI = new DisplayInformation(Color.pink, "rabbit-small");
    public DisplayInformation defaultDI2 = new DisplayInformation(Color.pink, "rabbit-large");

//Konstruktor for kaninen, der sætter dens max hunger og max age.
    public Rabbit() {
        super(75, 80);
    }
//Kaninens alder opdater dens udseende
    @Override
    public DisplayInformation getInformation() {
       if(age < 10) {
            return defaultDI;
        }
        return defaultDI2;
    }
//act metoden, der styrer hvad kaninen gør i løbet af en dag, og hvordan den interagerer med verdenen.
    @Override
    public void act(World world) {
//referere til metoden af samme navn, der styrer hvornår kaninen ældes, samt dens sult. og om den skal dø pga de to ting
        if(!updateAge(world) || !updateHunger(world)) {
            return;
        }

//Energiniveauet er baseret på kaninens alder.
        energy = Math.max(0, 100 - age);
//Hvis kaninen er i reproduktion cooldown, så reducerer vi den med 1.
        if(reproductionCooldown > 0) {
            reproductionCooldown--;
        }

        if(world.isDay()) {
//Hvis kaninen ikke er på en tile, men har en burrow, så flytter den til en tilfældig tom tile omkring burrowen.
            if(!world.isOnTile(this) && hasBurrow()) {
                Location burrowLocation = world.getLocation(burrow);
                Set<Location> exits = world.getEmptySurroundingTiles(burrowLocation);
                List<Location> exitList = new ArrayList<>(exits);
//Hvis der er nogen tomme tiles omkring burrowen, så flytter kaninen til en tilfældig af dem.
                if(!exitList.isEmpty()) {
                    Location exit = exitList.get(r.nextInt(exitList.size()));
                    world.setTile(exit, this);
                }
            }

            if(world.isOnTile(this)) {
                Location prevLocation = world.getLocation(this);
                //Kaninerne spiser det græs, der er på deres nuværende lokation.
                eatGrass(world, prevLocation);
                //Kaninerne forsøger at parre sig.
                reproduce(world);
                //Kaninerne forsøger at tilknytte sig en burrow i nærheden, ellers prøver de at grave deres egen burrow.
                tryToDigBurrow(world);
    
                Set<Location> neighbours = world.getEmptySurroundingTiles(prevLocation);
                List<Location> list = new ArrayList<>(neighbours);
    
                if(!list.isEmpty() && r.nextInt(100) < energy) { //Kaninernes sandsynlighed for at bevæge sig falder med alderen (tjek hvordan variablen energy udregnes).
                    Location nextLocation = list.get(r.nextInt(list.size()));
                    world.move(this, nextLocation);
                }
            }
        } else {
            seekBurrow(world);
        }
    }

    public void tryToDigBurrow(World world) {
        //Stop metoden, hvis kaninen er tilknyttet en burrow.
        if(hasBurrow()) {
            return;
        }

        Burrow existingBurrow = findBurrow(world);

        //Tjek om nærliggende tiles har en burrow, hvor der er plads til en kanin. Er der plads, så tilføj kaninen til den burrow.
        if(existingBurrow != null) {
            if(existingBurrow.addRabbit(this)) {
                burrow = existingBurrow;
                return;
            }
        }

        //Grav egen burrow, hvis ikke der var en nærliggende burrow med plads i.
        if(!hasBurrow() && r.nextDouble() < BURROW_CHANCE) {
            Location burrowLocation = world.getLocation(this);

            //Tjek om der er en non-blocking tile hvor de står, og sæt derefter en ny burrow på den tile inden(!) den tildeles kaninen.
            if(!world.containsNonBlocking(burrowLocation)) {
                Burrow newBurrow = new Burrow();

                world.setTile(burrowLocation, newBurrow);

                if(newBurrow.addRabbit(this)) {
                    burrow = newBurrow;
                }
            }
        }
    }

    private void seekBurrow(World world) {
        if (hasBurrow() && world.isOnTile(this)) {
            Location rabbitLocation = world.getLocation(this);
            Location burrowLocation = world.getLocation(burrow);
            
            //Fjern kaninerne, hvis det bliver nat mens de står på deres burrow.
            if(rabbitLocation.equals(burrowLocation)) {
                world.remove(this);
                return;
            }
//instantiering af variabler, der holder styr på kaninens og burrowens lokationer.
            int rabbitX = world.getLocation(this).getX();
            int rabbitY = world.getLocation(this).getY();
            int burrowX = world.getLocation(burrow).getX();
            int burrowY = world.getLocation(burrow).getY();
//Logik til at flytte kaninen mod burrowen, ved at ændre dens x og y koordinater.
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

            if(world.isTileEmpty(newLocation)) {
                world.move(this, newLocation);

                //Fjern kaninerne, når de står på deres burrow.
                if(newLocation.equals(burrowLocation)) {
                    world.remove(this);
                }
            }
        }
    }

    private Burrow findBurrow(World world) {
        Location currentLocation = world.getLocation(this);
//tjekker objektet på kaninens nuværende lokation, og hvis det er en burrow med plads, så returneres den.
        Object object = world.getNonBlocking(currentLocation);

        if(object instanceof Burrow existingBurrow && existingBurrow.hasSpace()) {
            return existingBurrow;
        }

        Set<Location> neighbours = world.getSurroundingTiles(currentLocation);

        for(Location location : neighbours) {
            object = world.getNonBlocking(location);

            if(object instanceof Burrow existingBurrow && existingBurrow.hasSpace()) {
                return existingBurrow;
            }
        }
        
        return null;
    }

    //Metode så kaniner kan parre sig.
    public void reproduce(World world) {
        //Aldersgrænse og de skal have spist nok inden da.
        if(age < 10 || hunger > 10 || reproductionCooldown > 0) {
            return;
        }
//tjek evt. det der står i bear.java, det er en lignende metode, men for bjørne.
        Location currentLocation = world.getLocation(this);

        Set<Location> neighbours = world.getSurroundingTiles(currentLocation);
        
        for(Location location : neighbours) {
            Object object = world.getTile(location);

            if(object instanceof Rabbit partner) {

                if(partner.age >= 10 && partner.hunger <= 10 && partner.reproductionCooldown == 0) {
                    Set<Location> emptyTiles = world.getEmptySurroundingTiles(currentLocation);
                    List<Location> list = new ArrayList<>(emptyTiles);

                    if(!list.isEmpty()) {
                        Location babyLocation = list.get(r.nextInt(list.size()));
                        Rabbit baby = new Rabbit();

                        world.setTile(babyLocation, baby);

                        increaseHunger(10);
                        partner.increaseHunger(10);

                        reproductionCooldown = World.getTotalDayDuration();
                        partner.reproductionCooldown = World.getTotalDayDuration();
                    }

                    return;
                }
            }
        }
    }
//Når den dør, så fjernes den fra burrowen, hvis den har en.
    @Override
    protected void onDeath(World world) {
        if(burrow != null) {
            burrow.removeRabbit(this);
            burrow = null;
        }
    }
//hvor den døde.
    @Override
    protected Location getDeathLocation(World world) {
        if(world.isOnTile(this)) {
            return world.getLocation(this);
        }
        return burrow == null ? null : world.getLocation(burrow);
    }
//mængden af kød kaninen giver
    @Override
    protected int getMeatAmount() {
        return 1;
    }
//har den et burrow?
    public boolean hasBurrow() {
        return burrow != null;
    }
//sætter burrowen til kaninen.
    public void setBurrow(Burrow burrow) {
        this.burrow = burrow;
    }
//returnerer burrowen til kaninen.
    public Burrow getBurrow() {
        return burrow;
    }
//sætter kaninens alder.
    public void setAge(int age) {
        this.age = age;
    }

    public void eatGrass() {
        //Kalder superklassens - Animal.java - reduceHunger-metode.
        reduceHunger(10);
    }
//spise tid, nu kan den spise og slette græsset fra verdenen.
    void eatGrass(World world, Location location) {
        Object object = world.getNonBlocking(location);

        if(object instanceof Grass) {
            world.delete(object);
            eatGrass();
        }
    }
}