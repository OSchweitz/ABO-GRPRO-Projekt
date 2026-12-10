package Plants;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Bush implements Actor, NonBlocking, DynamicDisplayInformationProvider {
    private int berries = 3;
    private int regrowthCooldown;
    private final Random r = new Random();
    private static final double BUSH_CHANCE = 0.1;
    public DisplayInformation defaultDI = new DisplayInformation(Color.magenta, "bush");
    public DisplayInformation berryDI = new DisplayInformation(Color.magenta, "bush-berries");

    @Override
    public void act(World world) {
        if(regrowthCooldown > 0) {
            regrowthCooldown--;
        } else if(berries < 3) {
            berries++;
            regrowthCooldown = 10;
        }

        Location currentLocation = world.getLocation(this);

        Set<Location> neighbours = world.getSurroundingTiles(currentLocation);
        List<Location> available = new ArrayList<>();

        for(Location neighbour : neighbours) {
            if(world.isTileEmpty(neighbour) && !world.containsNonBlocking(neighbour)) {
                available.add(neighbour);
            }
        }

        if(!available.isEmpty() && r.nextDouble() < BUSH_CHANCE) { //Sæt ny busk som "nabo" til nuværende busk med 10% chance.
            Location newBushLocation = available.get(r.nextInt(available.size()));
            if(!world.containsNonBlocking(newBushLocation) && world.isTileEmpty(newBushLocation)) { //Tjek om der er et objekt i forvejen.
                world.setTile(newBushLocation, new Bush());
            }
        }
    }

    public boolean hasBerries() {
        return berries > 0;
    }

    public int getBerryCount() {
        return berries;
    }

    public int eatBerry() {
        if(berries <= 0) {
            return 0;
        }
        berries--;
        regrowthCooldown = 10;
        return 5;
    }

    public void setBerryCount(int count) {
        berries = Math.max(0, Math.min(3, count));
    }

    @Override
    public DisplayInformation getInformation() {
        return hasBerries() ? berryDI : defaultDI;
    }
}