import itumulator.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainTest {
    @Test
    public void readsCapitalizedCarcassInput() throws Exception {
        World world = new World(5);

        Main.readFile("data/Tema 3/t3-1a.txt", world);

        long carcasses = world.getEntities().keySet().stream()
                .filter(Carcass.class::isInstance)
                .count();
        assertTrue(carcasses >= 2 && carcasses <= 5);
    }
}
