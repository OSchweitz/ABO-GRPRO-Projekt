package Animals;
import itumulator.world.Location;
import itumulator.world.World;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

public class Hunt {
    //Den skulle jo have mindst et udfald.
    public enum Outcome {
        No_Prey,
        Moved,
        Caught,
        Killed
    }
//For at gøre det lettest muligt, er der nu en klasse der kan sortere dyrene. Og gøre dem til et bytte for rovdyr.
    private final Class<?>[] preyTypes;
// nogle check for at se om det er et bytte og mængden, og hvis det er, så kan rovdyret jage det.
    public Hunt(Class<?> preyType) {
        if(preyType == null) {
            throw new IllegalArgumentException("Prey type cannot be null.");
        }
        this.preyTypes = new Class<?>[] { preyType };
    }

    public Hunt(Class<?>... preyTypes) {
        if(preyTypes == null || preyTypes.length == 0) {
            throw new IllegalArgumentException("At least one prey type is required.");
        }
        this.preyTypes = preyTypes.clone();
    }
//En metode der tjekker om rovdyret kan jage byttet, og hvis det kan, så jager det det.
    private boolean isPrey(Object object) {
        for(Class<?> preyType : preyTypes) {
            if(preyType != null && preyType.isInstance(object)) {
                return true;
            }
        }
        return false;
    }
//En metoder der fortæller Hvor der bliver jaget, hvem der jager og at den skal søge uden territory.
    public Outcome hunt(World world, Object hunter) {
        return hunt(world, hunter, null);
    }
//Vi opretter et map med byttedyrene og deres lokationer.
    public Outcome hunt(World world, Object hunter, Territory territory) {
        Location start = world.getLocation(hunter);
        Map<Location, Object> preyLocations = new HashMap<>();
//et for loop der tjekker alle entities i verdenen, og hvis det er et byttedyr, så tilføjes det til preyLocations.
        for(Map.Entry<Object, Location> entity : world.getEntities().entrySet()) {
            Location location = entity.getValue();
            if(isPrey(entity.getKey()) && location != null) {
                preyLocations.put(location, entity.getKey());
            }
        }
//Hvis der ikke er nogen byttedyr, så returneres No_Prey.
        if(preyLocations.isEmpty()) {
            return Outcome.No_Prey;
        }
//Vi opretter en kø og et map til at holde styr på de første skridt.
        Queue<Location> locations = new ArrayDeque<>();
        Map<Location, Location> firstSteps = new HashMap<>();
        locations.add(start);
        firstSteps.put(start, start);
//Et while loop der kører indtil køen er tom. Vi fjerner den første lokation fra køen og tjekker alle dens naboer.
        while(!locations.isEmpty()) {
            Location current = locations.remove();
//Hvis der er et territory, og naboen ikke er inden for territory, så fortsætter vi til næste nabo.
            for(Location neighbour : world.getSurroundingTiles(current)) {
                if(territory != null && !territory.contains(neighbour)) {
                    continue;
                }
//Tjekker om naboen er et byttedyr.
                Object prey = preyLocations.get(neighbour);
//Hvis det er et byttedyr, så tjekker vi om vi er på start lokationen. 
// Hvis vi er, så spiser vi byttet og returnerer Killed eller Caught afhængigt af om det var et Animal eller ej.
                if(prey != null) {
                    if(current.equals(start)) {
                        if(prey instanceof Edible edible) {
                            edible.onEaten(world);
                        } else {
                            world.delete(prey);
                        }

                        return prey instanceof Animal ? Outcome.Killed : Outcome.Caught;
                    }
//Hvis vi ikke er på start lokationen, så flytter vi jægeren til det første skridt mod byttet og returnerer Moved.
                    world.move(hunter, firstSteps.get(current));

                    return Outcome.Moved;
                }
                //Hvis naboen er tom, og vi ikke har besøgt den før, så tilføjer vi den til køen og opdaterer firstSteps.
                if(world.isTileEmpty(neighbour) && !firstSteps.containsKey(neighbour)) {
                    firstSteps.put(neighbour, current.equals(start) ? neighbour : firstSteps.get(current));
                    locations.add(neighbour);
                }
            }
        }
//Hvis vi har tjekket alle lokationer og ikke har fundet noget bytte, så returneres No_Prey.
        return Outcome.No_Prey;
    }
}