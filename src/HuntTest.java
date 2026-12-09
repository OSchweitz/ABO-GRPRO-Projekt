import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class HuntTest {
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
    public void wolfCatchesRabbitAtHungerThreshold() {
        World world = new World(5);
        Wolf wolf = new Wolf();
        Rabbit rabbit = new Rabbit();

        wolf.hunger = 9;
        world.setTile(new Location(1, 1), wolf);
        world.setTile(new Location(2, 1), rabbit);

        wolf.act(world);

        assertFalse(world.contains(rabbit));
        assertEquals(0, wolf.hunger);
    }

    @Test
    public void wolfMovesWhenThereIsNoPrey() {
        World world = new World(5);
        Wolf wolf = new Wolf();
        Location start = new Location(2, 2);
        world.setTile(start, wolf);

        wolf.act(world);

        assertNotEquals(start, world.getLocation(wolf));
    }
}
