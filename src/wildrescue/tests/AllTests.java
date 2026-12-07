package wildrescue.tests;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import wildrescue.exception.DuplicateIncidentException;
import wildrescue.exception.InvalidAnimalTypeException;
import wildrescue.exception.InvalidPriorityException;
import wildrescue.exception.InvalidReporterException;
import wildrescue.exception.InvalidTeamException;
import wildrescue.exception.MissingEquipmentException;
import wildrescue.exception.MissingLocationException;
import wildrescue.exception.RescueException;
import wildrescue.exception.RescueFileException;
import wildrescue.exception.TeamUnavailableException;
import wildrescue.fileio.FileManager;
import wildrescue.model.Animal;
import wildrescue.model.AnimalCategory;
import wildrescue.model.Condition;
import wildrescue.model.Equipment;
import wildrescue.model.IncidentStatus;
import wildrescue.model.Location;
import wildrescue.model.LocationType;
import wildrescue.model.PriorityLevel;
import wildrescue.model.Reporter;
import wildrescue.model.RescueIncident;
import wildrescue.model.RescueSkill;
import wildrescue.model.RescueTeam;
import wildrescue.model.TeamStatus;
import wildrescue.service.AssignmentService;
import wildrescue.service.ConcurrentProcessor;
import wildrescue.service.IncidentManager;
import wildrescue.service.PriorityCalculator;
import wildrescue.service.TeamManager;
import wildrescue.service.TeamMatcher;

// Self-checking tests
public class AllTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testPriority();
        testValidation();
        testTeamRules();
        testMatchingAndAssignment();
        testStatusRules();
        testFiles();
        testConcurrency();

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

    private static void testTeamRules() throws Exception {
        System.out.println("--- Team rules ---");
        RescueTeam t = team("TR", AnimalCategory.BIRD, null, 2);
        check("new team is Available", t.getStatus() == TeamStatus.AVAILABLE);
        t.addIncident();
        check("1 of 2 incidents: still Available", t.getStatus() == TeamStatus.AVAILABLE);
        t.addIncident();
        check("2 of 2 incidents: Assigned", t.getStatus() == TeamStatus.ASSIGNED);
        t.finishIncident();
        check("after one finishes: Available again", t.getStatus() == TeamStatus.AVAILABLE);
    }

    private static void testMatchingAndAssignment() throws Exception {
        System.out.println("--- Matching and assignment ---");
        TeamManager teams = new TeamManager();
        AssignmentService service = new AssignmentService(teams);
        TeamMatcher matcher = new TeamMatcher();

        RescueTeam busy = team("A-busy", AnimalCategory.BIRD, Equipment.NET, 3);
        busy.addIncident();
        RescueTeam free = team("B-free", AnimalCategory.BIRD, Equipment.NET, 3);
        RescueTeam reptileTeam = team("C-reptile", AnimalCategory.REPTILE, Equipment.NET, 3);
        RescueTeam offDuty = team("D-off", AnimalCategory.BIRD, Equipment.NET, 3);
        offDuty.setStatus(TeamStatus.UNAVAILABLE);
        teams.addTeam(busy);
        teams.addTeam(free);
        teams.addTeam(reptileTeam);
        teams.addTeam(offDuty);

        RescueIncident bird = incident("M1", AnimalCategory.BIRD, true, 1, Condition.INJURED,
                LocationType.TREE, false, equipmentList(Equipment.NET));
        List<RescueTeam> suitable = matcher.findSuitableTeams(bird, teams.getAll());
        check("only bird teams that are on duty suit a bird", suitable.size() == 2);
        check("lightest workload is ranked first", suitable.get(0) == free);

        boolean threw = false;
        try {
            service.assign(bird, offDuty);
        } catch (TeamUnavailableException e) {
            threw = true;
        }
        check("assigning an unavailable team is rejected", threw);

        RescueIncident needsLadder = incident("M2", AnimalCategory.BIRD, true, 1, Condition.INJURED,
                LocationType.TREE, false, equipmentList(Equipment.LADDER));
        threw = false;
        try {
            service.assign(needsLadder, free);
        } catch (MissingEquipmentException e) {
            threw = true;
        }
        check("assigning a team without the equipment is rejected", threw);
        check("no team has a ladder, so none suit", matcher.findSuitableTeams(needsLadder, teams.getAll()).isEmpty());
        service.holdAsPending(needsLadder);
        check("unmatched incident becomes Pending Assignment",
                needsLadder.getStatus() == IncidentStatus.PENDING_ASSIGNMENT);

        service.assign(bird, free);
        check("successful assignment sets status Assigned", bird.getStatus() == IncidentStatus.ASSIGNED);
        check("incident remembers the team", bird.getAssignedTeamId().equals("B-free"));
        check("team workload went up", free.getCurrentIncidents() == 1);
    }

    private static void testStatusRules() throws Exception {
        System.out.println("--- Status rules ---");
        TeamManager teams = new TeamManager();
        AssignmentService service = new AssignmentService(teams);
        RescueTeam t = team("S1", AnimalCategory.BIRD, null, 1);
        teams.addTeam(t);
        RescueIncident inc = incident("S-1", AnimalCategory.BIRD, true, 1, Condition.INJURED,
                LocationType.ROAD, false, null);

        service.assign(inc, t);
        check("team with max 1 is Assigned when full", t.getStatus() == TeamStatus.ASSIGNED);

        boolean threw = false;
        try {
            service.updateStatus(inc, IncidentStatus.COMPLETED);
        } catch (RescueException e) {
            threw = true;
        }
        check("Assigned cannot jump straight to Completed", threw);

        service.updateStatus(inc, IncidentStatus.IN_PROGRESS);
        service.updateStatus(inc, IncidentStatus.COMPLETED);
        check("completing frees the team", t.getStatus() == TeamStatus.AVAILABLE);
        check("team workload back to 0", t.getCurrentIncidents() == 0);
    }

    private static void testFiles() throws Exception {
        System.out.println("--- Files ---");
        FileManager files = new FileManager();

        IncidentManager original = new IncidentManager();
        RescueIncident inc = incident("INC-007", AnimalCategory.REPTILE, true, 2, Condition.TRAPPED,
                LocationType.DRAIN, true, equipmentList(Equipment.SNAKE_HOOK));
        new PriorityCalculator().assessPriority(inc);
        original.addIncident(inc);

        File temp = File.createTempFile("incidents", ".csv");
        temp.deleteOnExit();
        files.saveIncidents(temp.getPath(), original.getAll());
        IncidentManager loaded = new IncidentManager();
        int count = files.loadIncidents(temp.getPath(), loaded);
        check("one incident is loaded back", count == 1);
        RescueIncident back = loaded.findById("INC-007");
        check("saved and loaded incident match",
                back != null && back.toCsvLine().equals(inc.toCsvLine()));
        check("new IDs continue after the loaded one", loaded.generateNextId().equals("INC-008"));

        File bad = File.createTempFile("bad", ".csv");
        bad.deleteOnExit();
        PrintWriter writer = new PrintWriter(new FileWriter(bad));
        writer.println(FileManager.TEAMS_HEADER);
        writer.println("T-1,Ann,BIRD,FIRST_AID,NET,AVAILABLE,2,0");
        writer.println("T-2,Bob,DRAGON,FIRST_AID,NET,AVAILABLE,2,0");
        writer.println("T-3,Cy,BIRD");
        writer.println("T-4,Di,BIRD,,,AVAILABLE,notanumber,0");
        writer.close();
        TeamManager teams = new TeamManager();
        int loadedTeams = files.loadTeams(bad.getPath(), teams);
        check("only the one valid team line is loaded", loadedTeams == 1);
        check("three bad lines produce three warnings", files.getWarnings().size() == 3);

        boolean threw = false;
        try {
            files.loadTeams("no_such_folder/missing.csv", new TeamManager());
        } catch (RescueFileException e) {
            threw = true;
        }
        check("missing file gives RescueFileException", threw);

        File report = File.createTempFile("report", ".txt");
        report.deleteOnExit();
        files.generateReport(report.getPath(), original);
        check("report file is created and not empty", report.exists() && report.length() > 0);
    }

    private static void testConcurrency() throws Exception {
        System.out.println("--- Concurrency ---");
        PriorityCalculator calculator = new PriorityCalculator();
        ConcurrentProcessor processor = new ConcurrentProcessor();

        IncidentManager manager = new IncidentManager();
        int added = processor.simulateIncomingReports(50, manager, calculator);
        check("50 simultaneous reports are all added", added == 50 && manager.size() == 50);

        List<String> ids = new ArrayList<String>();
        List<RescueIncident> all = manager.getAll();
        boolean unique = true;
        for (int i = 0; i < all.size(); i++) {
            if (ids.contains(all.get(i).getIncidentId())) {
                unique = false;
            }
            ids.add(all.get(i).getIncidentId());
        }
        check("all 50 incident IDs are unique", unique);

        List<Integer> expected = new ArrayList<Integer>();
        for (int i = 0; i < all.size(); i++) {
            expected.add(calculator.calculateScore(all.get(i)));
            all.get(i).setPriority(0, PriorityLevel.LOW);
        }
        List<String> errors = processor.calculatePriorities(all, calculator);
        boolean same = errors.isEmpty();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getPriorityScore() != expected.get(i).intValue()) {
                same = false;
            }
        }
        check("threaded priorities equal one-by-one priorities", same);

        final RescueTeam single = team("RACE", AnimalCategory.BIRD, null, 1);
        final int[] wins = new int[1];
        List<Thread> threads = new ArrayList<Thread>();
        for (int i = 0; i < 10; i++) {
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        single.addIncident();
                        synchronized (wins) {
                            wins[0]++;
                        }
                    } catch (TeamUnavailableException e) {
                        // Ignore
                    }
                }
            });
            threads.add(thread);
        }
        for (int i = 0; i < threads.size(); i++) {
            threads.get(i).start();
        }
        for (int i = 0; i < threads.size(); i++) {
            threads.get(i).join();
        }
        check("10 threads, 1 free slot: exactly 1 succeeds", wins[0] == 1);
    }
}
