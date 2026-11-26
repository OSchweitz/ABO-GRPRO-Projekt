import itumulator.simulator.Actor;
import itumulator.world.World;

public class Dog implements Actor {
    Person person;

    public Dog(Person person) {
        this.person = person;
        person.setDog(this);
    }

    @Override
    public void act(World world) {
        
    }

    public Person getPerson() {
        return person;
    }
}
