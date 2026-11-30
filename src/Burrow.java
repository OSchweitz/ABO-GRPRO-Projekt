import itumulator.simulator.Actor;
import itumulator.world.World;
import java.util.ArrayList;
import java.util.List;

public class Burrow implements Actor {
    int populationLimit = 8; // Et hul kan ikke have flere end 8 kaniner.
    List<Rabbit> inhabitants = new ArrayList<>(populationLimit);

    @Override
    public void act(World world) {
        
    }

    public List<Rabbit> getInhabitants() {
        return inhabitants;
    }
}