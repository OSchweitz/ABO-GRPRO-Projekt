package Animals;
import itumulator.world.Location;
import itumulator.world.World;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

public class Hunt {
    public enum Outcome {
        No_Prey,
        Moved,
        Caught,
        Killed
    }

    private final Class<?>[] preyTypes;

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

    private boolean isPrey(Object object) {
        for(Class<?> preyType : preyTypes) {
            if(preyType != null && preyType.isInstance(object)) {
                return true;
            }
        }
        return false;
    }

    public Outcome hunt(World world, Object hunter) {
        return hunt(world, hunter, null);
    }

    public Outcome hunt(World world, Object hunter, Territory territory) {
        Location start = world.getLocation(hunter);
        Map<Location, Object> preyLocations = new HashMap<>();

        for(Map.Entry<Object, Location> entity : world.getEntities().entrySet()) {
            Location location = entity.getValue();
            if(isPrey(entity.getKey()) && location != null) {
                preyLocations.put(location, entity.getKey());
            }
        }

        if(preyLocations.isEmpty()) {
            return Outcome.No_Prey;
        }

        Queue<Location> locations = new ArrayDeque<>();
        Map<Location, Location> firstSteps = new HashMap<>();
        locations.add(start);
        firstSteps.put(start, start);

        while(!locations.isEmpty()) {
            Location current = locations.remove();

            for(Location neighbour : world.getSurroundingTiles(current)) {
                if(territory != null && !territory.contains(neighbour)) {
                    continue;
                }

                Object prey = preyLocations.get(neighbour);

                if(prey != null) {
                    if(current.equals(start)) {
                        if(prey instanceof Edible edible) {
                            edible.onEaten(world);
                        } else {
                            world.delete(prey);
                        }

                        return prey instanceof Animal ? Outcome.Killed : Outcome.Caught;
                    }

                    world.move(hunter, firstSteps.get(current));

                    return Outcome.Moved;
                }
                
                if(world.isTileEmpty(neighbour) && !firstSteps.containsKey(neighbour)) {
                    firstSteps.put(neighbour, current.equals(start) ? neighbour : firstSteps.get(current));
                    locations.add(neighbour);
                }
            }
        }

        return Outcome.No_Prey;
    }
}