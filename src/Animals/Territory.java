package Animals;
import itumulator.world.Location;
import itumulator.world.World;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

//Hvis du har brug for at spørge hvad et territorie er. Så bør du få dine penge tilbage fra uddannelsesystemet
public final class Territory {
    private final int radius;
    private Location center;
//et tjek der sikre radius er større end 0
    public Territory(int radius) {
         this.radius = radius;

        if(radius < 0) {
            throw new IllegalArgumentException("Territory radius cannot be negative.");
        }
    }
//sikre at der er en verden og at territoriet har en ejer
    public void establish(World world, Object owner) {
        Objects.requireNonNull(world, "World cannot be null.");
        Objects.requireNonNull(owner, "Territory owner cannot be null.");
//hvis centeret er lig nul find ejeren
        if(center == null) {
            center = world.getLocation(owner);
        }
    }
//Der skal være en location.
    public boolean contains(Location location) {
        Objects.requireNonNull(location, "Location cannot be null.");
        return center != null && distance(location, center) <= radius;
    }
//random kan ikke være null og etableres
    public boolean moveWithin(World world, Object owner, Random random) {
        Objects.requireNonNull(random, "Random cannot be null.");
        establish(world, owner);
//Instantiering af diverse ting.
        Location current = world.getLocation(owner);
        int currentDistance = distance(current, center);
        Set<Location> emptyTiles = world.getEmptySurroundingTiles(current);
        List<Location> destinations = new ArrayList<>();
//tjekker distance ifht. radius og tilføjer en destination
        for(Location location : emptyTiles) {
            if(currentDistance > radius) {
                if(distance(location, center) < currentDistance) {
                    destinations.add(location);
                }
            } else if(contains(location)) {
                destinations.add(location);
            }
        }
//hvis destinations er tom returner false
        if(destinations.isEmpty()) {
            return false;
        }
//ryk på ejeren
        world.move(owner, destinations.get(random.nextInt(destinations.size())));
        return true;
    }
//Koordinaterne i math.
    private int distance(Location first, Location second) {
        int xDistance = Math.abs(first.getX() - second.getX());
        int yDistance = Math.abs(first.getY() - second.getY());
        return Math.max(xDistance, yDistance);
    }
}