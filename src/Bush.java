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
    private final Random random = new Random();
    public DisplayInformation defaultDI = new DisplayInformation(Color.magenta, "bush");
    public DisplayInformation berryDI = new DisplayInformation(Color.magenta, "bush-berries");

    @Override
    public void act(World world) {
        if(regrowthCooldown > 0) {
            regrowthCooldown--;
        } else if(berries < 3) {
            berries++;
        }

        Location location = world.getLocation(this);
        Set<Location> neighbours = world.getSurroundingTiles(location);
        List<Location> available = new ArrayList<>();
        for(Location neighbour : neighbours) {
            if(world.isTileEmpty(neighbour)) {
                available.add(neighbour);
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

    public void setRandom(Random random) {
    //Er her mest for at kunne teste.  
      }

    @Override
    public DisplayInformation getInformation() {
        return hasBerries() ? berryDI : defaultDI;
    }
}
