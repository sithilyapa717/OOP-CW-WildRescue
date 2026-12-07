package wildrescue.tests;

import java.util.ArrayList;
import java.util.List;

import wildrescue.exception.DuplicateIncidentException;
import wildrescue.exception.InvalidAnimalTypeException;
import wildrescue.exception.InvalidPriorityException;
import wildrescue.exception.InvalidReporterException;
import wildrescue.exception.InvalidTeamException;
import wildrescue.exception.MissingLocationException;
import wildrescue.exception.RescueException;
import wildrescue.model.Animal;
import wildrescue.model.AnimalCategory;
import wildrescue.model.Condition;
import wildrescue.model.Equipment;
import wildrescue.model.Location;
import wildrescue.model.LocationType;
import wildrescue.model.PriorityLevel;
import wildrescue.model.Reporter;
import wildrescue.model.RescueIncident;
import wildrescue.model.RescueSkill;
import wildrescue.model.RescueTeam;
import wildrescue.service.IncidentManager;
import wildrescue.service.PriorityCalculator;

// Self-checking tests
public class AllTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testPriority();
        testValidation();

        System.out.println();
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    private static RescueIncident incident(String id, AnimalCategory category, boolean trait, int count,
                                           Condition condition, LocationType place, boolean danger,
                                           List<Equipment> equipment) throws RescueException {
        return new RescueIncident(id, Animal.create(category, trait), count, condition,
                new Location("Test place", place), danger, equipment, new ArrayList<RescueSkill>(),
                new Reporter("Tester", "0771234567"));
    }

    private static RescueTeam team(String id, AnimalCategory category, Equipment equipment, int max)
            throws RescueException {
        List<String> members = new ArrayList<String>();
        members.add("Member");
        List<AnimalCategory> categories = new ArrayList<AnimalCategory>();
        categories.add(category);
        List<Equipment> owned = new ArrayList<Equipment>();
        if (equipment != null) {
            owned.add(equipment);
        }
        return new RescueTeam(id, members, categories, new ArrayList<RescueSkill>(), owned, max);
    }

    private static List<Equipment> equipmentList(Equipment item) {
        List<Equipment> list = new ArrayList<Equipment>();
        if (item != null) {
            list.add(item);
        }
        return list;
    }

    private static void testPriority() throws Exception {
        System.out.println("--- Priority ---");
        PriorityCalculator calculator = new PriorityCalculator();

        RescueIncident critical = incident("T1", AnimalCategory.BIRD, true, 1, Condition.INJURED,
                LocationType.ROAD, true, null);
        calculator.assessPriority(critical);
        check("injured flying bird on road in danger scores 88", critical.getPriorityScore() == 88);
        check("score 88 is Critical", critical.getPriorityLevel() == PriorityLevel.CRITICAL);

        RescueIncident low = incident("T2", AnimalCategory.MAMMAL, false, 1, Condition.DISPLACED,
                LocationType.GARDEN, false, null);
        calculator.assessPriority(low);
        check("displaced small mammal in garden is Low", low.getPriorityLevel() == PriorityLevel.LOW);

        check("score 80 is Critical", calculator.levelForScore(80) == PriorityLevel.CRITICAL);
        check("score 79 is High", calculator.levelForScore(79) == PriorityLevel.HIGH);
        check("score 55 is High", calculator.levelForScore(55) == PriorityLevel.HIGH);
        check("score 54 is Medium", calculator.levelForScore(54) == PriorityLevel.MEDIUM);
        check("score 30 is Medium", calculator.levelForScore(30) == PriorityLevel.MEDIUM);
        check("score 29 is Low", calculator.levelForScore(29) == PriorityLevel.LOW);

        boolean threw = false;
        try {
            calculator.levelForScore(150);
        } catch (InvalidPriorityException e) {
            threw = true;
        }
        check("score 150 is rejected (InvalidPriorityException)", threw);

        IncidentManager manager = new IncidentManager();
        manager.addIncident(low);
        manager.addIncident(critical);
        check("Critical incident is sorted first", manager.getSortedByPriority().get(0) == critical);
    }

    private static void testValidation() throws Exception {
        System.out.println("--- Validation ---");

        boolean threw = false;
        try {
            Animal.parseCategory("dragon");
        } catch (InvalidAnimalTypeException e) {
            threw = true;
        }
        check("animal type 'dragon' is rejected", threw);
        check("animal type 'Bird' is accepted", Animal.parseCategory("Bird") == AnimalCategory.BIRD);

        threw = false;
        try {
            new Location("   ", LocationType.ROAD);
        } catch (MissingLocationException e) {
            threw = true;
        }
        check("empty location is rejected", threw);

        threw = false;
        try {
            new Reporter("Tester", "abc");
        } catch (InvalidReporterException e) {
            threw = true;
        }
        check("bad phone number is rejected", threw);

        threw = false;
        try {
            incident("T3", AnimalCategory.BIRD, true, 0, Condition.INJURED, LocationType.ROAD, false, null);
        } catch (InvalidPriorityException e) {
            threw = true;
        }
        check("animal count 0 is rejected", threw);

        IncidentManager manager = new IncidentManager();
        manager.addIncident(incident("DUP-1", AnimalCategory.BIRD, true, 1, Condition.INJURED,
                LocationType.ROAD, false, null));
        threw = false;
        try {
            manager.addIncident(incident("DUP-1", AnimalCategory.BIRD, true, 1, Condition.INJURED,
                    LocationType.ROAD, false, null));
        } catch (DuplicateIncidentException e) {
            threw = true;
        }
        check("duplicate incident ID is rejected", threw);

        threw = false;
        try {
            new RescueTeam("X", new ArrayList<String>(), new ArrayList<AnimalCategory>(),
                    null, null, 1);
        } catch (InvalidTeamException e) {
            threw = true;
        }
        check("team with no members is rejected", threw);
    }
}
