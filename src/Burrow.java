import itumulator.executable.DisplayInformation;
import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class Burrow implements Actor, NonBlocking {
    int populationLimit = 8; // Et hul kan ikke have flere end 8 kaniner.
    List<Rabbit> inhabitants = new ArrayList<>(populationLimit);
    public DisplayInformation defaultDI = new DisplayInformation(Color.darkGray, "resources\\images\\hole-small.png");

    @Override
    public void act(World world) {
        
    }

    public List<Rabbit> getInhabitants() {
        return inhabitants;
    }
}