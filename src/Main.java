import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {

    public static void main(String[] args) {
        //int size = 5;
        //Program p = new Program(size, 800, 75);

        //World w = p.getWorld();

        // w.setTile(new Location(0, 0), new <MyClass>());

        // p.setDisplayInformation(<MyClass>.class, new DisplayInformation(<Color>, "<ImageName>"));

        life();
    }

    public static void life() {
        int size = 15;
        int delay = 1000;
        int display_size = 800;
        int amount = 10;
        Random r = new Random();

        Program p = new Program(size, display_size, delay);
        World world = p.getWorld();

        DisplayInformation diPerson = new DisplayInformation(Color.red);
        DisplayInformation diDog = new DisplayInformation(Color.green);
        p.setDisplayInformation(Person.class, diPerson);
        p.setDisplayInformation(Dog.class, diDog);

        List<Person> personList = new ArrayList<>();

        for(int i = 0; i < amount; i++) {
            int x = r.nextInt(size);
            int y = r.nextInt(size);
            Location l = new Location(x, y);

            while(!world.isTileEmpty(l)) {
                x = r.nextInt(size);
                y = r.nextInt(size);

                l = new Location(x, y);
            }

            Person person = new Person();

            personList.add(person);

            world.setTile(l, person);
        }

        p.show();
        for(int i = 0; i < 200; i++) {
            p.simulate();
        }
    }
}