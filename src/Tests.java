import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Tests {
    World w;
    Program p;
    
    @BeforeEach 
    public void setUp() {
        p = new Program(5, 800, 75);
        w = new World(5);
    }

    @Test 
    public void personMovesDuringDay() {
        Person p = new Person();
        Location l = new Location(0, 0);
        w.setDay();
        w.setCurrentLocation(l);
        w.setTile(l, p);

        p.act(w);

        Location n = w.getLocation(p);
        assertSame(p, w.getTile(n));
        assertNotNull(n);
        assertNotEquals(l, n);
    }

    @Test 
    public void noFreeTiles() {
        Person p = new Person();
        Person p1 = new Person();
        Person p2 = new Person();
        Person p3 = new Person();

        Location l = new Location(0, 0);
        Location l1 = new Location(1, 0);
        Location l2 = new Location(0, 1);
        Location l3 = new Location(1, 1);

        w.setDay();
        w.setCurrentLocation(l);

        w.setTile(l, p);
        w.setTile(l1, p1);
        w.setTile(l2, p2);
        w.setTile(l3, p3);

        assertFalse(w.isTileEmpty(l));
        assertFalse(w.isTileEmpty(l1));
        assertFalse(w.isTileEmpty(l2));
        assertFalse(w.isTileEmpty(l3));

        Location prevLocation = w.getLocation(p);

        assertDoesNotThrow(() -> p.act(w));

        assertEquals(prevLocation, w.getLocation(p));
    }

    @Test 
    public void dogFollowsPerson() {
        World world = new World(10);
        Person p = new Person();
        Location personLocation = new Location(5, 5);
        Location dogLocation = new Location(4, 4);

        world.setDay();
        world.setTile(personLocation, p);

        Dog dog = new Dog(p);
        world.setTile(dogLocation, dog);

        for(int i = 0; i < 100; i++) {
            p.act(world);

            Location pLocation = world.getLocation(p);
            Location dLocation = world.getLocation(dog);

            int dx = Math.abs(pLocation.getX() - dLocation.getX());
            int dy = Math.abs(pLocation.getY() - dLocation.getY());

            assertEquals(1, Math.max(dx, dy));
        }
    }

    @Test 
    public void probabilityOfGettingDog() {
        World world = new World(50);
        world.setDay();

        List<Person> people = new ArrayList<>();

        for(int i = 0; i < 15; i++) {
            for(int j = 0; j < 15; j++) {
                Person p = new Person();

                Location l = new Location(1 + i * 3, 1 + j * 3);

                world.setTile(l, p);
                people.add(p);
            }
        }

        for(Person p : people) {
            p.act(world);
        }

        int dogOwners = 0;

        for(Person p : people) {
            if(p.hasDog()) {
                dogOwners++;
            }
        }

        assertTrue(dogOwners >= 40);
    }

    @Test
    public void rabbitCanDigBurrow() {
        World world = new World(5);
        world.setDay();

        Rabbit rabbit = new Rabbit();
        Location location = new Location(2, 2);

        world.setTile(location, rabbit);

        for(int i = 0; i < 100; i++) {
            rabbit.act(world);

            if(rabbit.hasBurrow()) {
                break;
            }
        }

        assertTrue(rabbit.hasBurrow());
        assertTrue(world.contains(rabbit.getBurrow()));
    }

    @Test
    public void burrowHasPopulationLimit() {
        Burrow burrow = new Burrow();

        Rabbit[] rabbits = new Rabbit[9];

        for(int i = 0; i < rabbits.length; i++) {
            rabbits[i] = new Rabbit();
        }

        for(int i = 0; i < 8; i++) {
            assertTrue(burrow.addRabbit(rabbits[i]));
        }

        assertFalse(burrow.addRabbit(rabbits[8]));
        assertEquals(8, burrow.getInhabitants().size());
    }

    @Test
    public void rabbitCanBeRemovedFromBurrow() {
        Burrow burrow = new Burrow();
        Rabbit rabbit = new Rabbit();

        assertTrue(burrow.addRabbit(rabbit));

        burrow.removeRabbit(rabbit);

        assertFalse(burrow.getInhabitants().contains(rabbit));
    }

    @Test
    public void rabbitsCanReproduce() {
        Rabbit r1 = new Rabbit();
        Rabbit r2 = new Rabbit();

        r1.setAge(20);
        r2.setAge(20);

        w.setTile(new Location(2, 2), r1);
        w.setTile(new Location(3, 2), r2);

        r1.reproduce(w);

        Set<Location> neighbours = w.getSurroundingTiles(new Location(2, 2));
        int rabbitCount = 0;

        for(Location location : neighbours) {
            if(w.getTile(location) instanceof Rabbit) {
                rabbitCount++;
            }
        }

        assertEquals(2, rabbitCount, "Der skal være to voksne kaniner og én baby.");
    }

    @Test
    public void rabbitReproductionAgeLimit() {
        Rabbit r1 = new Rabbit();
        Rabbit r2 = new Rabbit();

        r1.setAge(5);
        r2.setAge(5);

        w.setTile(new Location(2, 2), r1);
        w.setTile(new Location(3, 2), r2);

        r1.reproduce(w);

        Set<Location> neighbours = w.getSurroundingTiles(new Location(2, 2));
        int rabbitCount = 0;

        for(Location location : neighbours) {
            if(w.getTile(location) instanceof Rabbit) {
                rabbitCount++;
            }
        }

        assertEquals(1, rabbitCount, "Der skal kun være én kanin i de nærliggende tiles.");
    }

    @Test
    public void rabbitsCanShareBurrows() {
        Rabbit r = new Rabbit();
        Burrow b = new Burrow();

        w.setTile(new Location(2, 2), r);
        w.setTile(new Location(3, 2), b);

        r.tryToDigBurrow(w);

        assertSame(b, r.getBurrow());
        assertTrue(b.getInhabitants().contains(r));
    }
        @Test
    public void hunterMovesTowardMatchingPrey() {
        World world = new World(5);
        Wolf wolf = new Wolf();
        Rabbit rabbit = new Rabbit();
        Location wolfStart = new Location(0, 0);

        world.setTile(wolfStart, wolf);
        world.setTile(new Location(4, 4), rabbit);

        Hunt.Outcome outcome = new Hunt(Rabbit.class).hunt(world, wolf);

        assertEquals(Hunt.Outcome.Moved, outcome);
        assertEquals(new Location(1, 1), world.getLocation(wolf));
        assertEquals(new Location(4, 4), world.getLocation(rabbit));
    }

    @Test
    public void WolfvRabbit_when_Hungry() {
        World world = new World(5);
        Wolf wolf = new Wolf();
        Rabbit rabbit = new Rabbit();

        wolf.hunger = 9;
        world.setTile(new Location(1, 1), wolf);
        world.setTile(new Location(2, 1), rabbit);

        wolf.act(world);

        assertFalse(world.contains(rabbit));
        assertEquals(10, wolf.hunger);
        assertNotNull(world.getTile(new Location(2, 1)));
        assertEquals(1, ((Carcass) world.getTile(new Location(2, 1))).getMeatAmount());
    }

    @Test
    public void EatTheRich() {
        World world = new World(5);
        Wolf wolf = new Wolf();
        Rabbit rabbit = new Rabbit();
        Location carcassLocation = new Location(2, 1);
        world.setTile(new Location(1, 1), wolf);
        world.setTile(carcassLocation, rabbit);
        Hunt hunt = new Hunt(Rabbit.class, Carcass.class);

        assertEquals(Hunt.Outcome.Killed, hunt.hunt(world, wolf));
        Carcass carcass = (Carcass) world.getTile(carcassLocation);
        assertEquals(1, carcass.getMeatAmount());

        assertEquals(Hunt.Outcome.Caught, hunt.hunt(world, wolf));
        assertFalse(world.contains(carcass));
    }

    @Test
    public void wolfAndBearEatCarcasses() {
        World world = new World(5);
        Wolf wolf = new Wolf();
        Bear bear = new Bear();
        Carcass wolfFood = new Carcass(1);
        Carcass bearFood = new Carcass(1);
        wolf.hunger = 9;
        bear.hunger = 9;
        world.setTile(new Location(0, 0), wolf);
        world.setTile(new Location(1, 0), wolfFood);
        world.setTile(new Location(3, 3), bear);
        world.setTile(new Location(4, 3), bearFood);

        wolf.act(world);
        bear.act(world);

        assertFalse(world.contains(wolfFood));
        assertFalse(world.contains(bearFood));
        assertEquals(0, wolf.hunger);
        assertEquals(0, bear.hunger);
    }

    @Test
    public void animalDeathCreatesCarcassWithMeatBasedOnAnimalSize() {
        World world = new World(3);
        Bear bear = new Bear();
        bear.age = 20;
        Location location = new Location(1, 1);
        world.setTile(location, bear);

        bear.onEaten(world);

        assertEquals(3, ((Carcass) world.getTile(location)).getMeatAmount());
    }

    @Test
    public void hiddenRabbitLeavesCarcassAtItsBurrow() {
        World world = new World(3);
        Burrow burrow = new Burrow();
        Rabbit rabbit = new Rabbit();
        Location burrowLocation = new Location(1, 1);
        Location rabbitLocation = new Location(1, 2);
        world.setTile(burrowLocation, burrow);
        world.setTile(rabbitLocation, rabbit);
        burrow.addRabbit(rabbit);
        rabbit.setBurrow(burrow);
        world.remove(rabbit);

        rabbit.onEaten(world);

        assertEquals(1, ((Carcass) world.getTile(burrowLocation)).getMeatAmount());
    }

    @Test
    public void wolfMovesWhenThereIsNoPrey() {
        World world = new World(5);
        world.setDay();
        Wolf wolf = new Wolf();
        Location start = new Location(2, 2);
        world.setTile(start, wolf);

        wolf.act(world);

        assertNotEquals(start, world.getLocation(wolf));
    }

    @Test
    public void wolfDiesAndLeavesCarcass() {
        World world = new World(3);
        Wolf wolf = new Wolf();

        Location location = new Location(1, 1);
        world.setTile(location, wolf);

        wolf.onEaten(world);

        assertFalse(world.contains(wolf));
        assertFalse(wolf.isAlive());

        assertTrue(world.getTile(location) instanceof Carcass);
        assertEquals(1, ((Carcass) world.getTile(location)).getMeatAmount());
    }

    @Test
    public void wolvesCanFormPack() {
        Wolf w1 = new Wolf();
        Wolf w2 = new Wolf();
        Wolf w3 = new Wolf();

        Wolf.WolfPack pack = new Wolf.WolfPack(w1, w2, w3);

        assertSame(pack, w1.getPack());
        assertSame(pack, w2.getPack());
        assertSame(pack, w3.getPack());

        assertEquals(3, pack.size());
    }

    @Test
    public void wolvesCanShareBurrow() {
        World world = new World(5);

        Wolf w1 = new Wolf();
        Wolf w2 = new Wolf();

        Burrow burrow = new Burrow();

        world.setTile(new Location(2, 2), w1);
        world.setTile(new Location(3, 2), burrow);

        Wolf.WolfPack pack = new Wolf.WolfPack(w1, w2);

        burrow.setPack(pack);

        assertTrue(burrow.addWolf(w1));
        assertSame(burrow, w1.getBurrow());
        assertSame(pack, burrow.getPack());
    }

    @Test
    public void bearCanEatBerries() {
        World world = new World(5);
        world.setDay();

        Bear bear = new Bear();
        Bush bush = new Bush();

        bear.hunger = 10;

        world.setTile(new Location(2, 2), bear);
        world.setTile(new Location(3, 2), bush);

        bear.act(world);

        assertEquals(2, bush.getBerryCount());
        assertEquals(6, bear.getHunger());
    }

    @Test
    public void territoryHasCorrectRadius() {
        Territory territory = new Territory(3);

        Bear bear = new Bear();
        World world = new World(10);

        Location center = new Location(5, 5);
        world.setTile(center, bear);

        territory.establish(world, bear);

        assertTrue(territory.contains(new Location(5, 5)));
        assertTrue(territory.contains(new Location(8, 8)));
        assertFalse(territory.contains(new Location(9, 5)));
    }

    @Test
    public void berriesRegrowAfterCooldown() {
        World world = new World(5);
        Bush bush = new Bush();
        Location location = new Location(2, 2);

        world.setTile(location, bush);

        bush.eatBerry();

        assertEquals(2, bush.getBerryCount());

        for(int i = 0; i < 10; i++) {
            bush.act(world);
        }

        assertEquals(2, bush.getBerryCount());

        bush.act(world);

        assertEquals(3, bush.getBerryCount());
    }

    @Test
    public void carcassCanBeLoadedFromFile() throws Exception {
        World world = new World(5);

        Main.readFile("data/Tests/test-carcass.txt", world);

        assertTrue(world.getTile(new Location(2, 2)) instanceof Carcass);
    }

    @Test
    public void animalsLeaveCorrectMeatAmount() {
        World world = new World(5);

        Rabbit rabbit = new Rabbit();
        Wolf wolf = new Wolf();
        Bear bear = new Bear();

        Location rabbitLocation = new Location(1, 1);
        Location wolfLocation = new Location(2, 2);
        Location bearLocation = new Location(3, 3);

        world.setTile(rabbitLocation, rabbit);
        world.setTile(wolfLocation, wolf);
        world.setTile(bearLocation, bear);

        rabbit.onEaten(world);
        wolf.onEaten(world);
        bear.onEaten(world);

        assertEquals(1, ((Carcass) world.getTile(rabbitLocation)).getMeatAmount());
        assertEquals(1, ((Carcass) world.getTile(wolfLocation)).getMeatAmount());
        assertEquals(2, ((Carcass) world.getTile(bearLocation)).getMeatAmount());
    }

    @Test
    public void carcassDecaysAfterSpecifiedTime() {
        World world = new World(3);
        Location location = new Location(1, 1);
        Carcass carcass = new Carcass(2, 3);

        world.setTile(location, carcass);

        carcass.act(world);
        assertTrue(world.contains(carcass));

        carcass.act(world);
        assertTrue(world.contains(carcass));

        carcass.act(world);
        assertFalse(world.contains(carcass));
    }

    @Test
    public void fungiAppearsWhenInfectedCarcassDecays() {
        World world = new World(3);
        Location location = new Location(1, 1);
        Carcass carcass = new Carcass(2, 1);

        carcass.addFungi();
        world.setTile(location, carcass);

        carcass.act(world);

        assertFalse(world.contains(carcass));
        assertTrue(world.getNonBlocking(location) instanceof Fungi);
    }

    @Test
    public void fungiHasDifferentLifetimes() {
        World world = new World(5);
        Location smallLocation = new Location(1, 1);
        Location largeLocation = new Location(3, 3);

        Fungi smallFungi = new Fungi(15);
        Fungi largeFungi = new Fungi(25);

        world.setTile(smallLocation, smallFungi);
        world.setTile(largeLocation, largeFungi);

        for(int i = 0; i < 15; i++) {
            smallFungi.act(world);
            largeFungi.act(world);
        }

        assertFalse(world.contains(smallFungi));
        assertTrue(world.contains(largeFungi));

        for(int i = 0; i < 10; i++) {
            largeFungi.act(world);
        }

        assertFalse(world.contains(largeFungi));
    }
}