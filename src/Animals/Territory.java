package Animals;
import itumulator.world.Location;
import itumulator.world.World;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

//ALT du ser i denne fil er måske, måske ikke meget "inspireret" af den samme video jeg så tidligere >v<
public final class Territory {
    private final int radius;
    private Location center;

    public Territory(int radius) {
        if(radius < 0) {
            throw new IllegalArgumentException("Territory radius cannot be negative.");
        }

        this.radius = radius;
    }

    public void establish(World world, Object owner) {
        Objects.requireNonNull(world, "World cannot be null.");
        Objects.requireNonNull(owner, "Territory owner cannot be null.");

        if(center == null) {
            center = world.getLocation(owner);
        }
    }

    public boolean contains(Location location) {
        Objects.requireNonNull(location, "Location cannot be null.");
        return center != null && distance(location, center) <= radius;
    }

    public boolean moveWithin(World world, Object owner, Random random) {
        Objects.requireNonNull(random, "Random cannot be null.");
        establish(world, owner);

        Location current = world.getLocation(owner);
        int currentDistance = distance(current, center);
        Set<Location> emptyTiles = world.getEmptySurroundingTiles(current);
        List<Location> destinations = new ArrayList<>();

        for(Location location : emptyTiles) {
            if(currentDistance > radius) {
                if(distance(location, center) < currentDistance) {
                    destinations.add(location);
                }
            } else if(contains(location)) {
                destinations.add(location);
            }
        }

        if(destinations.isEmpty()) {
            return false;
        }

        world.move(owner, destinations.get(random.nextInt(destinations.size())));
        return true;
    }

    private int distance(Location first, Location second) {
        int xDistance = Math.abs(first.getX() - second.getX());
        int yDistance = Math.abs(first.getY() - second.getY());
        return Math.max(xDistance, yDistance);
    }
}