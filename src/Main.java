import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Random;

public class Main {

    public static void main(String[] args) throws Exception {
        //int size = 5;
        //Program p = new Program(size, 800, 75);

        //World w = p.getWorld();

        // w.setTile(new Location(0, 0), new <MyClass>());

        // p.setDisplayInformation(<MyClass>.class, new DisplayInformation(<Color>, "<ImageName>"));

        life();

        //readFile();
    }

    public static void life() {
        int size = 15;
        int delay = 1000;
        int display_size = 800;
        int amount = 10;
        Random r = new Random();
        Random r2 = new Random();

        Program p = new Program(size, display_size, delay);
        World world = p.getWorld();

        Burrow burrow = new Burrow();
        p.setDisplayInformation(Burrow.class, burrow.defaultDI); //Indsætter billede til ting, der skabes undervejs i programmets forløb / der kun skal sættes én af.

        Grass grass = new Grass();
        p.setDisplayInformation(Grass.class, grass.defaultDI);

        Location grassLocation = new Location(r.nextInt(size), r.nextInt(size));
        world.setTile(grassLocation, grass); //Sætter græs på en tilfældig tile inden kaninerne sættes.

        for(int i = 0; i < amount; i++) {
            int x = r.nextInt(size);
            int y = r.nextInt(size);
            Location l = new Location(x, y);

            while(!world.isTileEmpty(l) || world.containsNonBlocking(l)) {
                x = r.nextInt(size);
                y = r.nextInt(size);
    
                l = new Location(x, y);
            }

            Rabbit rabbit = new Rabbit();
            p.setDisplayInformation(Rabbit.class, rabbit.defaultDI);
            world.setTile(l, rabbit);



            
            Location l2 = new Location(r.nextInt(size), r.nextInt(size));
             while(!world.isTileEmpty(l2) || world.containsNonBlocking(l2)) {
                x = r.nextInt(size);
                y = r.nextInt(size);
    
                l2 = new Location(x, y);
            }
            Wolf wolf = new Wolf();
            p.setDisplayInformation(Wolf.class, wolf.defaultDI1);

            world.setTile(l2, wolf);
        }
        

        /* DisplayInformation diPerson = new DisplayInformation(Color.red);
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
        } */

        p.show();
        for(int i = 0; i < 200; i++) {
            p.simulate();
        }
    }

    static FileReader in = null;
    static BufferedReader br = null;
    public static void readFile() throws Exception {
        try {
            in = new FileReader("data/Tema 1/t1-1a.txt");
            br = new BufferedReader(in);

            String line;
            while((line = br.readLine()) != null) {
                System.out.println(line);
            }
        } catch(IOException e) {
            System.out.println("Error message: " + e.getMessage());
        } finally {
            if(in != null) {
                in.close();
            }
            if(br != null) {
                br.close();
            }
        }
    }
}