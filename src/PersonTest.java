import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import itumulator.world.Location;
import itumulator.world.World;
import java.util.ArrayList;
import java.util.List;

public class PersonTest {
    World w;
    
    @BeforeEach 
    public void setUp() {
        w = new World(2);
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
    public void burrowDoesNotExist() {
        Rabbit r = new Rabbit();
        Burrow b = new Burrow();

        r.setBurrow(b);

        Location l = new Location(0, 0);
        Location l1 = new Location(1, 0);

        w.setDay();
        w.setCurrentLocation(l);

        w.setTile(l, r);
        //w.setTile(l1, b);

        assertFalse(w.isTileEmpty(l));
        assertFalse(w.isTileEmpty(l1));
    }
}