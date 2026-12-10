package Plants;
import itumulator.executable.DisplayInformation;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Grass implements Actor, NonBlocking {
    private final Random r = new Random();
    private static final double GRASS_CHANCE = 0.1;
    public DisplayInformation defaultDI = new DisplayInformation(Color.green, "grass");

    @Override
    public void act(World world) {
        Location currentLocation = world.getLocation(this);

        Set<Location> neighbours = world.getSurroundingTiles(currentLocation);
        List<Location> available = new ArrayList<>();

        for(Location neighbour : neighbours) {
            if(world.isTileEmpty(neighbour) && !world.containsNonBlocking(neighbour)) {
                available.add(neighbour);
            }
        }

        if(!available.isEmpty() && r.nextDouble() < GRASS_CHANCE) { //Sæt nyt græs som "nabo" til nuværende græs med 10% chance.
            Location newGrassLocation = available.get(r.nextInt(available.size()));
            if(!world.containsNonBlocking(newGrassLocation) && world.isTileEmpty(newGrassLocation)) { //Tjek om der er et objekt i forvejen.
                world.setTile(newGrassLocation, new Grass());
            }
        }
    }
}