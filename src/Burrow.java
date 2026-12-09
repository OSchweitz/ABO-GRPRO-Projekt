import itumulator.executable.DisplayInformation;
import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class Burrow implements Actor, NonBlocking {
    private final int populationLimit = 8; // Et hul kan ikke have flere end 8 kaniner.
    private final List<Rabbit> inhabitants = new ArrayList<>();
    public DisplayInformation defaultDI = new DisplayInformation(Color.darkGray, "hole-small");

    @Override
    public void act(World world) {
        
    }

    public boolean addRabbit(Rabbit rabbit) {
        if(rabbit != null && inhabitants.size() < populationLimit && !inhabitants.contains(rabbit)) {
            inhabitants.add(rabbit);
            return true;
        }

        return false;
    }

    public void removeRabbit(Rabbit rabbit) {
        inhabitants.remove(rabbit);
    }
    
    public List<Rabbit> getInhabitants() {
        return inhabitants;
    }

    public boolean hasSpace() {
        return inhabitants.size() < populationLimit;
    }
}