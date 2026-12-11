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

import Animals.Carcass;

public class Fungi implements Actor, NonBlocking {
    private final Random r = new Random();
    private final int lifetime;
    private int remainingLife;
    private static final int SPREAD_RADIUS =  3;
    private static final double FUNGI_CHANCE = 0.1;

    public DisplayInformation defaultDI = new DisplayInformation(Color.white, "fungi");

    public Fungi() {
        this(20);
    }

    public Fungi(int lifetime) {
        if(lifetime <= 0) {
            throw new IllegalArgumentException("Lifetime must be positive.");
        }

        this.lifetime = lifetime;
        this.remainingLife = lifetime;
    }

    @Override
    public void act(World world) {
        Location currentLocation = world.getLocation(this);
        boolean nearbyCarcass = false;

        for(Location location : world.getSurroundingTiles(currentLocation, SPREAD_RADIUS)) {
            Object object = world.getTile(location);

            if(object instanceof Carcass carcass && !carcass.hasFungi()) {
                nearbyCarcass = true;
                break;
            }
        }

        if(!nearbyCarcass) {
            remainingLife--;
        } else {
            remainingLife = lifetime;
        }

        if(remainingLife <= 0) {
            world.delete(this);
            return;
        }

        spread(world);
    }

    private void spread(World world) {
        Location currentLocation = world.getLocation(this);
        List<Carcass> carcasses = new ArrayList<>();

        for(Location location : world.getSurroundingTiles(currentLocation, SPREAD_RADIUS)) {
            Object object = world.getTile(location);

            if(object instanceof Carcass carcass && !carcass.hasFungi()) {
                carcasses.add(carcass);
            }
        }

        if(!carcasses.isEmpty() && r.nextDouble() < FUNGI_CHANCE) {
            Carcass target = carcasses.get(r.nextInt(carcasses.size()));

            target.addFungi();
        }
    }
}