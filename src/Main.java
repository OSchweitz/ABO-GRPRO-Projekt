import Animals.Bear;
import Animals.Burrow;
import Animals.Carcass;
import Animals.Rabbit;
import Animals.Wolf;
import Plants.Bush;
import Plants.Fungi;
import Plants.Grass;
import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Random;

public class Main {
    private static final String DEFAULT_SCENARIO = "data/Tema 1/t1-1c.txt";

    public static void main(String[] args) throws Exception {
        //int size = 5;
        //Program p = new Program(size, 800, 75);

        //World w = p.getWorld();

        // w.setTile(new Location(0, 0), new <MyClass>());

        // p.setDisplayInformation(<MyClass>.class, new DisplayInformation(<Color>, "<ImageName>"));

        life();
    }

    public static void life() throws Exception {
        String filename = DEFAULT_SCENARIO;

        int size = getWorldSize(filename);
        int delay = 1000;
        int display_size = 800;

        Program p = new Program(size, display_size, delay);
        World world = p.getWorld();

        p.setDisplayInformation(Burrow.class, new Burrow().defaultDI); //Indsætter billede til ting, der skabes undervejs i programmets forløb.
        p.setDisplayInformation(Grass.class, new Grass().defaultDI);
        p.setDisplayInformation(Rabbit.class, new Rabbit().defaultDI);
        p.setDisplayInformation(Wolf.class, new Wolf().getInformation());
        p.setDisplayInformation(Bear.class, new Bear().getInformation());
        p.setDisplayInformation(Bush.class, new Bush().defaultDI);
        p.setDisplayInformation(Carcass.class, new Carcass().defaultDI);
        p.setDisplayInformation(Fungi.class, new Fungi().defaultDI);

        readFile(filename, world);

        p.show();
        for(int i = 0; i < 200; i++) {
            p.simulate();
        }
    }

    public static void readFile(String filename, World world) throws IOException {
        Random r = new Random();

        try(BufferedReader br = new BufferedReader(new FileReader(filename))) {
            br.readLine();

            String line;
            while((line = br.readLine()) != null) {
                if(line.trim().isEmpty()) {
                    continue;
                }

                String[] object = line.trim().split("\\s+");

                if(object.length < 2) {
                    throw new IllegalArgumentException("Invalid input line: " + line);
                }
                
                String type = object[0].toLowerCase(java.util.Locale.ROOT);

                if(type.equals("carcass") && object.length >= 3 && object[1].equalsIgnoreCase("fungi")) {
                    int amount = getRandomAmount(object[2], r);

                    for(int i = 0; i < amount; i++) {
                        Location location;

                        do {
                            location = new Location(r.nextInt(world.getSize()), r.nextInt(world.getSize()));
                        } while(!world.isTileEmpty(location) || world.containsNonBlocking(location));

                        Carcass carcass = new Carcass();
                        carcass.addFungi();

                        world.setTile(location, carcass);
                    }

                    continue;
                }



                int amount = getRandomAmount(object[1], r);
                Location specifiedLocation = null;
                if(object.length >= 3) {
                    specifiedLocation = parseLocation(object[2], world.getSize());
                }
                java.util.List<Wolf> lineWolves = new java.util.ArrayList<>();

                for(int i = 0; i < amount; i++) {
                    Location l;
                    if(specifiedLocation != null) {
                        l = specifiedLocation;
                        specifiedLocation = null;
                    } else {
                        l = new Location(r.nextInt(world.getSize()), r.nextInt(world.getSize()));
                    }
                    
                    while(true) {
                        boolean canPlace;

                        if(type.equals("grass") || type.equals("burrow")
                                || type.equals("bush") || type.equals("berry")) {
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

                        case "wolf" -> {
                            Wolf wolf = new Wolf();
                            world.setTile(l, wolf);
                            lineWolves.add(wolf);
                        }

                        case "bear" -> world.setTile(l, new Bear());

                        case "carcass" -> world.setTile(l, new Carcass());

                        case "bush", "berry" -> world.setTile(l, new Bush());

                        default -> throw new IllegalArgumentException("Unknown object type: " + type);
                    }
                }

                if(type.equals("wolf") && lineWolves.size() > 1) {
                    new Wolf.WolfPack(lineWolves.toArray(new Wolf[0]));
                }
            }
        }
    }

    public static int getRandomAmount(String amountString, Random r) {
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

    private static Location parseLocation(String text, int worldSize) {
        if(text == null) {
            return null;
        }
        String coordinates = text.trim();
        if(coordinates.startsWith("(") && coordinates.endsWith(")") ) {
            coordinates = coordinates.substring(1, coordinates.length() - 1);
        }
        String[] parts = coordinates.split(",");
        if(parts.length != 2) {
            return null;
        }
        int x = Integer.parseInt(parts[0].trim());
        int y = Integer.parseInt(parts[1].trim());
        if(x < 0 || y < 0 || x >= worldSize || y >= worldSize) {
            throw new IllegalArgumentException("Coordinate outside world: (" + x + "," + y + ")");
        }
        return new Location(x, y);
    }
}