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
    Random r = new Random();
    public DisplayInformation defaultDI = new DisplayInformation(Color.green, "grass");

    @Override
    public void act(World world) {
        Location currentLocation = world.getLocation(this);

        Set<Location> neighbours = world.getEmptySurroundingTiles(currentLocation);
        List<Location> list = new ArrayList<>(neighbours);

        double chanceOfGrass = 0.1;
        if(!list.isEmpty() && r.nextDouble() < chanceOfGrass) { //Sæt nyt græs som "nabo" til nuværende græs med 10% chance.
            Location newGrassLocation = list.get(r.nextInt(list.size()));
            if(!world.containsNonBlocking(newGrassLocation) && world.isTileEmpty(newGrassLocation)) { //Tjek om der er et objekt i forvejen.
                world.setTile(newGrassLocation, new Grass());
            }
        }
    }
}