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
    int age = 0; // Age er regnet i hvor mange steps kaninen har levet.
    int hunger = 100;
    int energy = 100;
    int reproductionCooldown = 0;
    boolean alive = true;
    Burrow burrow;
    private final Random r = new Random();

    public DisplayInformation defaultDI = new DisplayInformation(Color.pink, "rabbit-small");

    @Override
    public void act(World world) {
        //Energiniveauet er baseret på kaninens alder.
        energy = Math.max(0, 100 - age);
        
        //Kaninerne skal blive lidt sultne for hvert step (størstedelen mister de efter move, som sker senere).
        hunger--;
        
        if(reproductionCooldown > 0) {
            reproductionCooldown--;
        }
        
        if(world.isDay()) {

            if(!world.isOnTile(this) && hasBurrow()) {
                Location burrowLocation = world.getLocation(burrow);
                Set<Location> exits = world.getEmptySurroundingTiles(burrowLocation);
                List<Location> exitList = new ArrayList<>(exits);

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
                    //Kaninerne bruger yderligere 5 hunger på at bevæge sig.
                    hunger -= 5;
                }
            }
        } else {
            seekBurrow(world);
        }

        age++; // Kaninens age opdateres hvert step, kan ændres til hver day/night cycle for optimering, men ik sikker på om det er nødvendigt.

        if (hunger <= 0 || age >= 100) {
            die(world);
            return;
        }
    }

    void tryToDigBurrow(World world) {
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
        double chanceOfBurrow = 0.25;
        if(!hasBurrow() && r.nextDouble() < chanceOfBurrow) {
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

            if(world.isTileEmpty(newLocation)) {
                world.move(this, newLocation);
                hunger -= 5;

                //Fjern kaninerne, når de står på deres burrow.
                if(newLocation.equals(burrowLocation)) {
                    world.remove(this);
                }
            }
        }
    }

    private Burrow findBurrow(World world) {
        Location currentLocation = world.getLocation(this);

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

    void die(World world) { // Ved ik om det er nødvendigt at have det her som en metode, men bruger det her indtil videre
        alive = false;

        if(hasBurrow()) {
            burrow.removeRabbit(this);
        }

        world.delete(this);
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

    public int getHunger() {
        return hunger;
    }

    public void eatGrass() {
        //Sætter grænsen på hunger til 100, så kaninerne ikke kan overspise.
        hunger = Math.min(100, hunger + 10);
    }

    void eatGrass(World world, Location location) {
        Object object = world.getNonBlocking(location);

        if(object instanceof Grass) {
            world.delete(object);
            eatGrass();
        }
    }
}