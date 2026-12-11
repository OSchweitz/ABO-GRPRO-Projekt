package Animals;
import Plants.Bush;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;


public class Bear extends Animal implements DynamicDisplayInformationProvider {
    private final Random r = new Random();
    DisplayInformation defaultDI1 = new DisplayInformation(Color.orange, "bear-small");
    DisplayInformation defaultDI2 = new DisplayInformation(Color.orange, "bear");
    DisplayInformation defaultDI3 = new DisplayInformation(Color.orange, "bear-small-sleeping");
    DisplayInformation defaultDI4 = new DisplayInformation(Color.orange, "bear-sleeping");
    private boolean sleeping;
    int reproductionCooldown = 0;
//Konstruktor for bjørnen, der sætter dens max hunger og max age.
    public Bear() {
        super(125, 200);
    }

    @Override
    //hvordan den ser ud når den sover. ifht. alder, så skifter den billede.
    public DisplayInformation getInformation() {
        if(sleeping) {
            return age < 20 ? defaultDI3 : defaultDI4;
        }
        return age < 20 ? defaultDI1 : defaultDI2;
    }
    
    //hunt linjerne håber dog at lortet virker, så en times lang tutorial på hvordan det måske kunne laves.
    private final Hunt hunt = new Hunt(Rabbit.class, Wolf.class, Carcass.class);
    private static final int HowHungry_beforeHunt = 100;
    private final Territory territory = new Territory(3);


    //act metoden, der styrer hvad bjørnen gør i løbet af en dag, og hvordan den interagerer med verdenen.
    @Override
    public void act(World world) {

    //referere til metoden af samme navn, der styrer hvordan bjørnen ældes og hvornår den skifter billede. samt dens sult. og om den skal dø pga de to ting
        if (!updateAge(world) || !updateHunger(world)) {
            return;
        }
//tjekker om bjørnen er i reproduktion cooldown, hvis ja, så reducerer vi den med 1.
        if(reproductionCooldown > 0) {
            reproductionCooldown--;
        }
//tjekker om det er nat, hvis ja, så sætter vi sleeping til true og returnerer.
        if(world.isNight()) {
            sleeping = true;
            return;
        }
//bjørnen er vågen, så vi sætter sleeping til false.
        sleeping = false;
//bjørnen etablerer sit territory, så den kan bevæge sig indenfor det.
        territory.establish(world, this);
//bjørnen spiser bær, hvis der er nogen i nærheden. referere til metoden af samme navn.
        eatBerries(world);
//referere til metoden af samme navn, der styrer hvordan bjørnen reproducerer sig.
        reproduce(world);

//JAGT TID, kun hvis bjørnen er sulten nok, så vil den forsøge at jage. 
        if(hunger >= HowHungry_beforeHunt) {
            Hunt.Outcome outcome = hunt.hunt(world, this, territory);
//Hvis bjørnen har fanget noget, så reducerer vi dens sult med 100 og returnerer.
            if(outcome == Hunt.Outcome.Caught) {
                reduceHunger(100);
                return;
            }
//outcomes
            if(outcome == Hunt.Outcome.Moved || outcome == Hunt.Outcome.Killed) {
                return;
            }
        }
//Hvis bjørnen ikke har fanget noget, så vil den bevæge sig tilfældigt indenfor sit territory.
        territory.moveWithin(world, this, r);
    }
//mængden af kød, der kan fås fra bjørnen, afhænger af dens alder. Hvis den er under 20 dage gammel, får man 2 kød, ellers får man 3 kød.
    @Override
    protected int getMeatAmount() {
        return age < 20 ? 2 : 3;
    }

    //Tyv stjålet fra Rabbit.java
    void reproduce(World world) {
        //Aldersgrænse og de skal have spist nok inden da.
        if(age < 20 || hunger > 20 || reproductionCooldown > 0) {
            return;
        }
    //bruger getlocation fra world til at få lokationen af bjørnen
        Location currentLocation = world.getLocation(this);
    //bruger getSurroundingTiles fra world til at få alle nabo lokationer
        Set<Location> neighbours = world.getSurroundingTiles(currentLocation);
    //gennemgår hver enkelt nabolokation
        for(Location location : neighbours) {
            Object object = world.getTile(location);
    //tjekker om objektet på lokationen er en bjørn
            if(object instanceof Bear partner) {
    //tjekker om partneren er gammel nok, har spist nok og ikke er i reproduktion cooldown            
                if(partner.age >= 20 && partner.hunger <= 20 && partner.reproductionCooldown == 0) {
                    Set<Location> emptyTiles = world.getEmptySurroundingTiles(currentLocation);
                    List<Location> list = new ArrayList<>(emptyTiles);
    //tjekker om der er nogen tomme lokationer, hvis ja, så laver den en baby bjørn på en tilfældig tom lokation                
                    if(!list.isEmpty()) {
                        Location babyLocation = list.get(r.nextInt(list.size()));
                        Bear baby = new Bear();
                        
                        world.setTile(babyLocation, baby);
     //øger sulten for begge bjørne, og sætter reproduktion cooldown for begge bjørne                   
                        hunger += 20;
                        partner.hunger += 20;
                       
                        reproductionCooldown = World.getTotalDayDuration();
                        partner.reproductionCooldown = World.getTotalDayDuration();
                    }
                    
                    return;
                }
            }
        }
    }
    //Metode så bjørnen kan spise bær, hvis der er nogen i nærheden.
    private void eatBerries(World world) {
        if(hunger <= 0) {
            return;
        }
//bruger getlocation fra world til at få lokationen af bjørnen
        Location currentLocation = world.getLocation(this);

//Tjekker om der er et objekt.
        Object object = world.getNonBlocking(currentLocation);
//Hvis objektet er en busk, og den har bær, så spiser bjørnen et bær, og reducerer sulten med energien fra bæret.
        if(object instanceof Bush bush && bush.hasBerries()) {
            int energy = bush.eatBerry();
            hunger = Math.max(0, hunger - energy);
            return;
        }
//For loop der tjekker om der er nogen nabo lokationer udenfor territory.
        for(Location neighbour : world.getSurroundingTiles(currentLocation)) {
            if(!territory.contains(neighbour)) {
                continue;
            }
//Tjekker om der er et nonblocking objekt på nabo lokationen.
            object = world.getNonBlocking(neighbour);
//Hvis objektet er en busk, og den har bær, så spiser bjørnen et bær, og reducerer sulten med energien fra bæret.
            if(object instanceof Bush bush && bush.hasBerries()) {
                int energy = bush.eatBerry();
                hunger = Math.max(0, hunger - energy);
                return;
            }
        }
    }
}