package Animals;
/*Dynamiske billeder bruges til at skabe forskel mellem de døde dyr.
Tænkte det ville være bedst at lave ene ny fil så det var mere overskueligt.
håber at dyr der dør gør det ordentligt nu.
*/
import Plants.Fungi;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;

public class Carcass implements Actor, Edible, DynamicDisplayInformationProvider {
    private int meatAmount;
    private final int originalMeatAmount;
    private int age;
    private final int decayTime;
    private boolean hasFungi = false;

    public final DisplayInformation smallDI = new DisplayInformation(Color.blue, "carcass-small");
    public final DisplayInformation defaultDI = new DisplayInformation(Color.blue, "carcass");

    public Carcass() {
        this(2);
    }

    public Carcass(int meatAmount) {
        this(meatAmount, 60);
    }

    public Carcass(int meatAmount, int decayTime) {
        if(meatAmount <= 0 || decayTime <= 0) {
            throw new IllegalArgumentException("Invalid carcass values.");
        }

        this.meatAmount = meatAmount;
        this.decayTime = decayTime;
        this.originalMeatAmount = meatAmount;
    }

    @Override
    public void act(World world) {
        age++;

        if(age >= decayTime) {
            Location location = world.getLocation(this);

            world.delete(this);

            if(hasFungi) {
                if(!world.containsNonBlocking(location)) {
                    world.setTile(location, new Fungi(calculateFungiLifetime()));
                }
            }
        }
    }

    @Override
    public void onEaten(World world) {
        meatAmount--;
        if(meatAmount <= 0) {
            world.delete(this);
        }
    }

    public int getMeatAmount() {
        return meatAmount;
    }

    public void addFungi() {
        hasFungi = true;
    }

    public boolean hasFungi() {
        return hasFungi;
    }

    public int getOriginalMeatAmount() {
        return originalMeatAmount;
    }

    private int calculateFungiLifetime() {
        return 10 + originalMeatAmount * 5;
    }

    @Override
    public DisplayInformation getInformation() {
        return meatAmount == 1 ? smallDI : defaultDI;
    }
}