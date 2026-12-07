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
    int hunger = 20;
    // int energy = 100; // Lige nu bruger vi ikke energy, men i stedet bruger age i de situationer vi skal udregne energi (som i movement)
    boolean alive = true;
    Burrow burrow;
    private final Random r = new Random();

    public DisplayInformation defaultDI = new DisplayInformation(Color.pink, "rabbit-small");

    @Override
    public void act(World world) {
        /* if(world.isNight()) {
            seekBurrow(world);
        } else if(world.isDay() && !world.isOnTile(this) && world.isTileEmpty(world.getLocation(burrow))) { //Tjek om det er morgen, og om kaninerne eksisterer i verden, men ikke på en tile
            world.setTile(world.getLocation(burrow), this); //Sæt kaninerne på den tile, hvor deres burrow er
        } else {
            Location prevLocation = world.getLocation(this);
            tryToDigBurrow(world);

            Set<Location> neighbours = world.getEmptySurroundingTiles(prevLocation);
            List<Location> list = new ArrayList<>(neighbours);

            if(!list.isEmpty()) {
                Location nextLocation = list.get(r.nextInt(list.size()));
                world.move(this, nextLocation);
            }
        } */

       //Tester lige rundt med andre måder, siden kaniner fucker (burrow / spawn location efter det bliver dag)
       if(world.isDay()) {
            if(world.isDay() && !world.isOnTile(this)) {
                world.setTile(world.getLocation(burrow), this);
            }
            Location prevLocation = world.getLocation(this);
            tryToDigBurrow(world);

            Set<Location> neighbours = world.getEmptySurroundingTiles(prevLocation);
            List<Location> list = new ArrayList<>(neighbours);

            if(!list.isEmpty() && r.nextInt(100) > age) { // For at simulere energy, er der en chance for at kaniner ikke bevæger sig baseret på deres age.
                Location nextLocation = list.get(r.nextInt(list.size()));
                world.move(this, nextLocation);
                String objectType = "" + world.getNonBlocking(nextLocation);
                boolean isOnGrass = objectType.startsWith("Grass");
                if(isOnGrass && hunger < 10) {
                    world.delete(world.getNonBlocking(nextLocation));
                    eatGrass();
                }
                hunger--;
            }

            Set<Location> allNeighbours = world.getSurroundingTiles();
            List<Location> allList = new ArrayList<>(allNeighbours);

            for (Object neighbourRabbit : allList) {
                
            }
        } else {
            seekBurrow(world);
        }

        age++; // Kaninens age opdateres hvert step, kan ændres til hver day/night cycle for optimering, men ik sikker på om det er nødvendigt.

        if (hunger <= 0 || age >= 100) {
            die(world);
        }
    }

    private void tryToDigBurrow(World world) {
        double chanceOfBurrow = 0.25;
        if(!hasBurrow() && r.nextDouble() < chanceOfBurrow) {
            Location burrowLocation = world.getLocation(this);

            burrow = new Burrow();
            setBurrow(burrow);

            if(!world.containsNonBlocking(burrowLocation)) {
                world.setTile(burrowLocation, burrow);
            }
        }
    }

    private void seekBurrow(World world) {
        if (hasBurrow() && world.isOnTile(this)) {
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
                hunger--;
            }

            if(world.isNight() && newLocation.equals(world.getLocation(burrow))) {
                world.remove(this); //Fjern kaninerne, hvis deres lokation overlapper med deres burrow
            }
        }
    }

    private void die(World world) { // Ved ik om det er nødvendigt at have det her som en metode, men bruger det her indtil videre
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
        hunger += 10;
    }
}