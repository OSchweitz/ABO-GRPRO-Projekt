/*Dynamiske billeder bruges til at skabe forskel mellem de døde dyr.
Tænkte det ville være bedst at lave ene ny fil så det var mere overskueligt.
håber at dyr der dør gør det ordentligt nu.
*/
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.World;
import java.awt.Color;

public class Carcass implements Edible, DynamicDisplayInformationProvider {
    private int meatAmount;
    public final DisplayInformation smallDI = new DisplayInformation(Color.gray, "carcass-small");
    public final DisplayInformation defaultDI = new DisplayInformation(Color.gray, "carcass");

    public Carcass() {
        this(2);
    }

    public Carcass(int meatAmount) {
        if(meatAmount <= 0) {
            throw new IllegalArgumentException("A carcass must contain at least one portion of meat.");
        }
        this.meatAmount = meatAmount;
    }

    @Override
    public void onEaten(World world) {
        meatAmount--;
        if(meatAmount == 0) {
            world.delete(this);
        }
    }

    public int getMeatAmount() {
        return meatAmount;
    }

    @Override
    public DisplayInformation getInformation() {
        return meatAmount == 1 ? smallDI : defaultDI;
    }
}
