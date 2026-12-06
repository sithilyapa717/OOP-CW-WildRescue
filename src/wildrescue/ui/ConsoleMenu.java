package wildrescue.ui;

import java.util.List;

import wildrescue.exception.RescueFileException;
import wildrescue.fileio.FileManager;
import wildrescue.service.AssignmentService;
import wildrescue.service.ConcurrentProcessor;
import wildrescue.service.IncidentManager;
import wildrescue.service.PriorityCalculator;
import wildrescue.service.TeamManager;
import wildrescue.service.TeamMatcher;

// Console menu
public class ConsoleMenu {
    private static final String TEAMS_FILE = "data/teams.csv";
    private static final String INCIDENTS_FILE = "data/incidents.csv";
    private static final String REPORT_FILE = "data/report.txt";

    private final InputHelper input = new InputHelper();
    private final IncidentManager incidentManager = new IncidentManager();
    private final TeamManager teamManager = new TeamManager();
    private final PriorityCalculator calculator = new PriorityCalculator();
    private final TeamMatcher matcher = new TeamMatcher();
    private final AssignmentService assignmentService = new AssignmentService(teamManager);
    private final ConcurrentProcessor processor = new ConcurrentProcessor();
    private final FileManager fileManager = new FileManager();

    public void run() {
        loadData();
        boolean running = true;
        while (running) {
            printMenu();
            int choice = input.readInt("Your choice: ", 0, 13);
            System.out.println();
            running = handleChoice(choice);
            System.out.println();
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("==============================================");
        System.out.println("  Urban Wildlife Rescue Coordination System");
        System.out.println("==============================================");
        System.out.println(" 0. Exit");
    }

    private boolean handleChoice(int choice) {
        if (choice == 0) {
            return false;
        }
        System.out.println("This option is not ready yet.");
        return true;
    }

    private void loadData() {
        try {
            int teams = fileManager.loadTeams(TEAMS_FILE, teamManager);
            System.out.println("Loaded " + teams + " teams.");
            showWarnings();
        } catch (RescueFileException e) {
            System.out.println("Could not load teams: " + e.getMessage());
        }
        try {
            int incidents = fileManager.loadIncidents(INCIDENTS_FILE, incidentManager);
            System.out.println("Loaded " + incidents + " incidents.");
            showWarnings();
        } catch (RescueFileException e) {
            System.out.println("Could not load incidents: " + e.getMessage());
        }
        System.out.println();
    }

    private void showWarnings() {
        List<String> warnings = fileManager.getWarnings();
        for (int i = 0; i < warnings.size(); i++) {
            System.out.println("  Warning: " + warnings.get(i));
        }
    }
}
