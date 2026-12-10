package Animals;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class Burrow implements Actor, NonBlocking, DynamicDisplayInformationProvider {
    private final int populationLimit = 8; // Et hul kan ikke have flere end 8 kaniner. Eller ulve for den sags skyld :p
    private final List<Rabbit> inhabitants = new ArrayList<>();
    private final List<Wolf> wolves = new ArrayList<>();
    private Wolf.WolfPack pack;
    private boolean wolfBurrow;
    public DisplayInformation defaultDI = new DisplayInformation(Color.darkGray, "hole-small");
    public DisplayInformation wolfBurrowDI = new DisplayInformation(Color.darkGray, "hole");

    @Override
    public DisplayInformation getInformation() {
        return wolfBurrow ? wolfBurrowDI : defaultDI;
    }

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

    public boolean addWolf(Wolf wolf) {
        if(wolf == null || wolves.size() >= populationLimit || wolves.contains(wolf)) {
            return false;
        }

        if(pack == null) {
            pack = wolf.getPack();
        }

        if(pack != null && wolf.getPack() == null) {
            wolf.setPack(pack);
        }

        if(pack != wolf.getPack()) {
            return false;
        }

        wolves.add(wolf);
        wolfBurrow = true;
        wolf.setBurrow(this);

        return true;
    }

    public void removeWolf(Wolf wolf) {
        wolves.remove(wolf);
    }

    public List<Wolf> getWolves() {
        return wolves;
    }

    public Wolf.WolfPack getPack() {
        return pack;
    }

    public void setPack(Wolf.WolfPack pack) {
        this.pack = pack;
        if(pack != null) {
            wolfBurrow = true;
        }
    }
}