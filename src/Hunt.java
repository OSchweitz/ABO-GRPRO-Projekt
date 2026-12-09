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
        Caught
    }

    private final Class<?> preyType; //Det her møj burde give os noget flexibilitet, så vi kan lave en generisk hunt, der kan bruges til både wolf og rabbit når de skal have mad

    public Hunt(Class<?> preyType) {
        if(preyType == null) {
            throw new IllegalArgumentException("Prey type cannot be null.");
        }
        this.preyType = preyType;
    }

    public Outcome hunt(World world, Object hunter) {
        Location start = world.getLocation(hunter);
        Map<Location, Object> preyLocations = new HashMap<>();

        for(Map.Entry<Object, Location> entity : world.getEntities().entrySet()) {
            Location location = entity.getValue();
            if(preyType.isInstance(entity.getKey()) && location != null) {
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
                Object prey = preyLocations.get(neighbour);
                if(prey != null) {
                    if(current.equals(start)) {
                        world.delete(prey);
                        return Outcome.Caught;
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
