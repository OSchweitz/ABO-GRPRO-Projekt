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
    }

    public static void life() throws Exception {
        String filename = "data/Tema 2/t2-1c.txt";

        int size = getWorldSize(filename);
        int delay = 1000;
        int display_size = 800;

        Program p = new Program(size, display_size, delay);
        World world = p.getWorld();

        p.setDisplayInformation(Burrow.class, new Burrow().defaultDI); //Indsætter billede til ting, der skabes undervejs i programmets forløb.
        p.setDisplayInformation(Grass.class, new Grass().defaultDI);
        p.setDisplayInformation(Rabbit.class, new Rabbit().defaultDI);
        p.setDisplayInformation(Wolf.class, new Wolf().defaultDI1);

        readFile(filename, world);

        p.show();
        for(int i = 0; i < 200; i++) {
            p.simulate();
        }
    }

    static FileReader in = null;
    static BufferedReader br = null;
    public static void readFile(String filename, World world) throws IOException {
        Random r = new Random();

        try(BufferedReader br = new BufferedReader(new FileReader(filename))) {
            br.readLine();

            String line;
            while((line = br.readLine()) != null) {
                String[] object = line.trim().split("\\s+");
                String type = object[0];
                int amount = getRandomAmount(object[1]);

                for(int i = 0; i < amount; i++) {
                    Location l = new Location(r.nextInt(world.getSize()), r.nextInt(world.getSize()));
                    
                    while(true) {
                        boolean canPlace;

                        if(type.equals("grass") || type.equals("burrow")) {
                            canPlace = !world.containsNonBlocking(l);
                        } else {
                            canPlace = world.isTileEmpty(l);
                        }

                        if(canPlace) {
                            break;
                        }

                        l = new Location(r.nextInt(world.getSize()), r.nextInt(world.getSize()));
                    }

                    switch(type) {
                        case "grass" -> world.setTile(l, new Grass());

                        case "rabbit" -> world.setTile(l, new Rabbit());

                        case "burrow" -> world.setTile(l, new Burrow());

                        case "wolf" -> world.setTile(l, new Wolf());

                        default -> throw new IllegalArgumentException("Unknown object type: " + type);
                    }
                }
            }
        } catch(IOException e) {
            System.out.println("Error message: " + e.getMessage());
        } finally {
            if(br != null) {
                br.close();
            }
        }
    }

    public static int getRandomAmount(String amountString) {
        Random r = new Random();

        if(amountString.contains("-")) {
            String[] amountInterval = amountString.split("-");

            int min = Integer.parseInt(amountInterval[0]);
            int max = Integer.parseInt(amountInterval[1]);

            return r.nextInt(max - min + 1) + min;
        }

        return Integer.parseInt(amountString);
    }

    public static int getWorldSize(String filename) throws IOException {
        try(BufferedReader br = new BufferedReader(new FileReader(filename))) {
            return Integer.parseInt(br.readLine().trim());
        }
    }
}