package wildrescue.ui;

import java.util.ArrayList;
import java.util.List;

import wildrescue.exception.InvalidAnimalTypeException;
import wildrescue.exception.InvalidReporterException;
import wildrescue.exception.InvalidTeamException;
import wildrescue.exception.MissingLocationException;
import wildrescue.exception.RescueException;
import wildrescue.exception.RescueFileException;
import wildrescue.fileio.FileManager;
import wildrescue.model.Animal;
import wildrescue.model.AnimalCategory;
import wildrescue.model.Condition;
import wildrescue.model.Equipment;
import wildrescue.model.IncidentStatus;
import wildrescue.model.Location;
import wildrescue.model.LocationType;
import wildrescue.model.Reporter;
import wildrescue.model.RescueIncident;
import wildrescue.model.RescueSkill;
import wildrescue.model.RescueTeam;
import wildrescue.service.AssignmentService;
import wildrescue.service.ConcurrentProcessor;
import wildrescue.service.IncidentManager;
import wildrescue.service.PriorityCalculator;
import wildrescue.service.TeamManager;
import wildrescue.service.TeamMatcher;
import wildrescue.service.TeamSearchTask;
import wildrescue.util.Logger;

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
        autoSave();
        System.out.println("Data saved. Goodbye!");
    }

    private void printMenu() {
        System.out.println("==============================================");
        System.out.println("  Urban Wildlife Rescue Coordination System");
        System.out.println("==============================================");
        System.out.println(" 1. Report a new incident");
        System.out.println(" 2. List all incidents (most urgent first)");
        System.out.println(" 3. View one incident");
        System.out.println(" 4. Register a rescue team");
        System.out.println(" 5. List rescue teams");
        System.out.println(" 6. Search suitable teams for an incident");
        System.out.println(" 7. Assign a team to an incident");
        System.out.println(" 8. Update an incident's status");
        System.out.println(" 9. Search teams for ALL waiting incidents (threads)");
        System.out.println("10. Recalculate ALL priorities (threads)");
        System.out.println("11. Simulate incoming reports (threads)");
        System.out.println("12. Generate completed/pending report");
        System.out.println("13. Save data now");
        System.out.println(" 0. Exit");
    }

    private boolean handleChoice(int choice) {
        switch (choice) {
            case 1:
                reportIncident();
                break;
            case 2:
                listIncidents();
                break;
            case 3:
                viewIncident();
                break;
            case 4:
                registerTeam();
                break;
            case 5:
                listTeams();
                break;
            case 6:
                searchTeamsForIncident();
                break;
            case 7:
                assignTeam();
                break;
            case 8:
                updateStatus();
                break;
            case 9:
                searchForAllWaiting();
                break;
            case 10:
                recalculateAll();
                break;
            case 11:
                simulateReports();
                break;
            case 12:
                makeReport();
                break;
            case 13:
                autoSave();
                break;
            default:
                return false;
        }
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

    private void autoSave() {
        try {
            fileManager.saveIncidents(INCIDENTS_FILE, incidentManager.getAll());
            fileManager.saveTeams(TEAMS_FILE, teamManager.getAll());
            System.out.println("(Data saved.)");
        } catch (RescueFileException e) {
            System.out.println("ERROR: could not save data: " + e.getMessage());
        }
    }

    private void reportIncident() {
        System.out.println("--- Report a new incident ---");
        AnimalCategory category = askAnimalType();
        boolean trait = askAnimalTrait(category);
        Animal animal = Animal.create(category, trait);
        int count = input.readInt("Number of animals: ", 1, 1000);
        Condition condition = Condition.values()[input.chooseIndex("Animal condition:", Condition.values())];
        LocationType locationType = LocationType.values()[input.chooseIndex("Type of place:", LocationType.values())];
        Location location = askLocation(locationType);
        boolean danger = input.readYesNo("Is there immediate danger (to the animal or people)?");
        List<Equipment> equipment = askEquipment("Special requirements - equipment needed:");
        List<RescueSkill> skills = askSkills("Special requirements - skills needed:");
        Reporter reporter = askReporter();

        try {
            String id = incidentManager.generateNextId();
            RescueIncident incident = new RescueIncident(id, animal, count, condition,
                    location, danger, equipment, skills, reporter);
            calculator.assessPriority(incident);
            incidentManager.addIncident(incident);
            System.out.println();
            System.out.println("Incident " + id + " recorded. Priority: "
                    + incident.getPriorityLevel().getDisplayName()
                    + " (score " + incident.getPriorityScore() + ")");
            Logger.info("New incident " + id + " reported.");

            List<RescueTeam> suitable = matcher.findSuitableTeams(incident, teamManager.getAll());
            if (suitable.isEmpty()) {
                assignmentService.holdAsPending(incident);
                System.out.println("No suitable team is available. The incident is now Pending Assignment.");
            } else {
                System.out.println("Suitable teams found: use option 7 to assign one.");
                printTeamList(suitable);
            }
            autoSave();
        } catch (RescueException e) {
            System.out.println("Could not record the incident: " + e.getMessage());
            Logger.error("Report failed: " + e.getMessage());
        }
    }

    private AnimalCategory askAnimalType() {
        while (true) {
            String text = input.readLine("Animal type (bird / reptile / mammal): ");
            try {
                return Animal.parseCategory(text);
            } catch (InvalidAnimalTypeException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private boolean askAnimalTrait(AnimalCategory category) {
        switch (category) {
            case BIRD:
                return input.readYesNo("Can the bird fly?");
            case REPTILE:
                return input.readYesNo("Is the reptile venomous?");
            default:
                return input.readYesNo("Is the mammal large?");
        }
    }

    private Location askLocation(LocationType type) {
        while (true) {
            String description = input.readLine("Approximate location (street, landmark, area): ");
            try {
                return new Location(description, type);
            } catch (MissingLocationException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private Reporter askReporter() {
        while (true) {
            String name = input.readLine("Reporter name: ");
            String phone = input.readLine("Reporter phone number: ");
            try {
                return new Reporter(name, phone);
            } catch (InvalidReporterException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private List<Equipment> askEquipment(String title) {
        List<Integer> picked = input.chooseIndexes(title, Equipment.values());
        List<Equipment> result = new ArrayList<Equipment>();
        for (int i = 0; i < picked.size(); i++) {
            result.add(Equipment.values()[picked.get(i)]);
        }
        return result;
    }

    private List<RescueSkill> askSkills(String title) {
        List<Integer> picked = input.chooseIndexes(title, RescueSkill.values());
        List<RescueSkill> result = new ArrayList<RescueSkill>();
        for (int i = 0; i < picked.size(); i++) {
            result.add(RescueSkill.values()[picked.get(i)]);
        }
        return result;
    }

    private List<AnimalCategory> askCategories(String title) {
        List<Integer> picked = input.chooseIndexes(title, AnimalCategory.values());
        List<AnimalCategory> result = new ArrayList<AnimalCategory>();
        for (int i = 0; i < picked.size(); i++) {
            result.add(AnimalCategory.values()[picked.get(i)]);
        }
        return result;
    }

    private void listIncidents() {
        List<RescueIncident> sorted = incidentManager.getSortedByPriority();
        if (sorted.isEmpty()) {
            System.out.println("There are no incidents yet.");
            return;
        }
        System.out.println("--- All incidents (Critical first) ---");
        for (int i = 0; i < sorted.size(); i++) {
            System.out.println(sorted.get(i).toSummaryLine());
        }
    }

    private void viewIncident() {
        RescueIncident incident = askIncident();
        if (incident != null) {
            System.out.println(incident.toDetailText());
        }
    }

    private RescueIncident askIncident() {
        String id = input.readNonEmpty("Incident ID (for example INC-001): ");
        RescueIncident incident = incidentManager.findById(id);
        if (incident == null) {
            System.out.println("No incident has the ID '" + id + "'.");
        }
        return incident;
    }

    private void registerTeam() {
        System.out.println("--- Register a rescue team ---");
        String teamId = input.readNonEmpty("Team ID (for example T-06): ");
        String memberText = input.readNonEmpty("Member names, separated by commas: ");
        List<String> members = new ArrayList<String>();
        String[] parts = memberText.split(",");
        for (int i = 0; i < parts.length; i++) {
            String name = parts[i].trim();
            if (!name.isEmpty()) {
                members.add(name.replace(';', ' '));
            }
        }
        List<AnimalCategory> categories = askCategories("Animal categories the team handles:");
        List<RescueSkill> skills = askSkills("Team skills:");
        List<Equipment> equipment = askEquipment("Team equipment:");
        int max = input.readInt("Maximum simultaneous incidents (1-10): ", 1, 10);
        try {
            RescueTeam team = new RescueTeam(teamId, members, categories, skills, equipment, max);
            teamManager.addTeam(team);
            System.out.println("Team " + team.getTeamId() + " registered.");
            Logger.info("Team " + team.getTeamId() + " registered.");
            autoSave();
        } catch (InvalidTeamException e) {
            System.out.println("Could not register the team: " + e.getMessage());
            Logger.error("Team registration failed: " + e.getMessage());
        }
    }

    private void listTeams() {
        List<RescueTeam> teams = teamManager.getAll();
        if (teams.isEmpty()) {
            System.out.println("There are no teams yet.");
            return;
        }
        System.out.println("--- Rescue teams ---");
        printTeamList(teams);
    }

    private void printTeamList(List<RescueTeam> teams) {
        for (int i = 0; i < teams.size(); i++) {
            System.out.println(teams.get(i).toSummaryLine());
        }
    }

    private void searchTeamsForIncident() {
        RescueIncident incident = askIncident();
        if (incident == null) {
            return;
        }
        List<RescueTeam> all = teamManager.getAll();
        List<RescueTeam> suitable = matcher.findSuitableTeams(incident, all);
        System.out.println("Suitable teams for " + incident.getIncidentId() + " (best first):");
        if (suitable.isEmpty()) {
            System.out.println("  none");
        } else {
            printTeamList(suitable);
        }
        System.out.println("Teams that do NOT suit it:");
        for (int i = 0; i < all.size(); i++) {
            String reason = matcher.getRejectionReason(incident, all.get(i));
            if (reason != null) {
                System.out.println("  " + all.get(i).getTeamId() + ": " + reason);
            }
        }
    }

    private void assignTeam() {
        RescueIncident incident = askIncident();
        if (incident == null) {
            return;
        }
        List<RescueTeam> suitable = matcher.findSuitableTeams(incident, teamManager.getAll());
        if (suitable.isEmpty()) {
            System.out.println("No suitable team is currently available for this incident.");
        } else {
            System.out.println("Suitable teams (best first):");
            printTeamList(suitable);
        }
        String teamId = input.readNonEmpty("Team ID to assign: ");
        RescueTeam team = teamManager.findById(teamId);
        if (team == null) {
            System.out.println("No team has the ID '" + teamId + "'.");
            return;
        }
        try {
            assignmentService.assign(incident, team);
            System.out.println("Team " + team.getTeamId() + " assigned to " + incident.getIncidentId() + ".");
            autoSave();
        } catch (RescueException e) {
            System.out.println("Cannot assign: " + e.getMessage());
            Logger.error("Assignment failed: " + e.getMessage());
            if (suitable.isEmpty()) {
                assignmentService.holdAsPending(incident);
                System.out.println("The incident stays Pending Assignment.");
                autoSave();
            }
        }
    }

    private void updateStatus() {
        RescueIncident incident = askIncident();
        if (incident == null) {
            return;
        }
        System.out.println("Current status: " + incident.getStatus().getDisplayName());
        IncidentStatus newStatus = IncidentStatus.values()[input.chooseIndex("New status:", IncidentStatus.values())];
        boolean sure = input.readYesNo("Change status to " + newStatus.getDisplayName() + "?");
        if (!sure) {
            System.out.println("No change made.");
            return;
        }
        try {
            assignmentService.updateStatus(incident, newStatus);
            System.out.println("Status updated.");
            autoSave();
        } catch (RescueException e) {
            System.out.println("Cannot update: " + e.getMessage());
        }
    }

    private void searchForAllWaiting() {
        List<RescueIncident> waiting = incidentManager.getWaitingForTeam();
        if (waiting.isEmpty()) {
            System.out.println("No incidents are waiting for a team.");
            return;
        }
        System.out.println("Searching for " + waiting.size() + " incidents at the same time...");
        List<TeamSearchTask> results = processor.searchTeams(waiting, teamManager.getAll(), matcher);
        for (int i = 0; i < results.size(); i++) {
            RescueIncident incident = results.get(i).getIncident();
            List<RescueTeam> found = results.get(i).getResult();
            if (found.isEmpty()) {
                assignmentService.holdAsPending(incident);
                System.out.println(incident.getIncidentId() + " (" + incident.getPriorityLevel().getDisplayName()
                        + "): no suitable team - Pending Assignment");
            } else {
                System.out.println(incident.getIncidentId() + " (" + incident.getPriorityLevel().getDisplayName()
                        + "): best team is " + found.get(0).getTeamId() + " (" + found.size() + " suitable)");
            }
        }
        System.out.println("Use option 7 to assign the teams you choose.");
        autoSave();
    }

    private void recalculateAll() {
        List<RescueIncident> all = incidentManager.getAll();
        System.out.println("Calculating " + all.size() + " priorities at the same time...");
        List<String> errors = processor.calculatePriorities(all, calculator);
        System.out.println("Done. " + (all.size() - errors.size()) + " succeeded, " + errors.size() + " failed.");
        for (int i = 0; i < errors.size(); i++) {
            System.out.println("  " + errors.get(i));
        }
        autoSave();
    }

    private void simulateReports() {
        int count = input.readInt("How many simultaneous reports (1-50)? ", 1, 50);
        int added = processor.simulateIncomingReports(count, incidentManager, calculator);
        System.out.println(added + " of " + count + " reports were added. Every one got its own unique ID.");
        autoSave();
    }

    private void makeReport() {
        try {
            fileManager.generateReport(REPORT_FILE, incidentManager);
            System.out.println("Report written to " + REPORT_FILE);
        } catch (RescueFileException e) {
            System.out.println("Could not write the report: " + e.getMessage());
        }
    }
}
