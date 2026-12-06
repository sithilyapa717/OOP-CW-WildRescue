package wildrescue.fileio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import wildrescue.exception.InvalidCsvDataException;
import wildrescue.exception.RescueException;
import wildrescue.exception.RescueFileException;
import wildrescue.model.Animal;
import wildrescue.model.AnimalCategory;
import wildrescue.model.Condition;
import wildrescue.model.Equipment;
import wildrescue.model.IncidentStatus;
import wildrescue.model.Location;
import wildrescue.model.LocationType;
import wildrescue.model.PriorityLevel;
import wildrescue.model.RescueIncident;
import wildrescue.model.RescueSkill;
import wildrescue.model.RescueTeam;
import wildrescue.model.Reporter;
import wildrescue.model.TeamStatus;
import wildrescue.service.IncidentManager;
import wildrescue.service.TeamManager;
import wildrescue.util.CsvText;
import wildrescue.util.Logger;

// CSV file handling
public class FileManager {
    public static final String TEAMS_HEADER =
            "teamId,members,categories,skills,equipment,status,maxIncidents,currentIncidents";
    public static final String INCIDENTS_HEADER =
            "incidentId,animalCategory,animalTrait,animalCount,condition,locationDescription,"
            + "locationType,immediateDanger,requiredEquipment,requiredSkills,reporterName,"
            + "reporterPhone,priorityScore,priorityLevel,status,assignedTeamId";

    private static final int TEAM_FIELDS = 8;
    private static final int INCIDENT_FIELDS = 16;

    private final List<String> warnings = new ArrayList<String>();

    public List<String> getWarnings() {
        return new ArrayList<String>(warnings);
    }

    public int loadTeams(String path, TeamManager manager) throws RescueFileException {
        warnings.clear();
        List<String> lines = readAllLines(path);
        int loaded = 0;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("teamId")) {
                continue;
            }
            try {
                RescueTeam team = parseTeam(line);
                manager.addTeam(team);
                loaded++;
            } catch (RescueException e) {
                addWarning("teams file line " + (i + 1) + " skipped: " + e.getMessage());
            }
        }
        Logger.info("Loaded " + loaded + " teams from " + path);
        return loaded;
    }

    private RescueTeam parseTeam(String line) throws RescueException {
        String[] fields = line.split(",", -1);
        if (fields.length != TEAM_FIELDS) {
            throw new InvalidCsvDataException("expected " + TEAM_FIELDS + " columns but found " + fields.length);
        }
        List<String> members = CsvText.splitItems(fields[1]);
        List<AnimalCategory> categories = parseCategoryList(fields[2]);
        List<RescueSkill> skills = parseSkillList(fields[3]);
        List<Equipment> equipment = parseEquipmentList(fields[4]);
        TeamStatus status = (TeamStatus) findByName(TeamStatus.values(), fields[5], "team status");
        int max = parseInt(fields[6], "max incidents");
        int current = parseInt(fields[7], "current incidents");

        RescueTeam team = new RescueTeam(fields[0], members, categories, skills, equipment, max, status);
        team.setCurrentIncidents(current);
        return team;
    }

    public int loadIncidents(String path, IncidentManager manager) throws RescueFileException {
        warnings.clear();
        List<String> lines = readAllLines(path);
        int loaded = 0;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("incidentId")) {
                continue;
            }
            try {
                RescueIncident incident = parseIncident(line);
                manager.addIncident(incident);
                loaded++;
            } catch (RescueException e) {
                addWarning("incidents file line " + (i + 1) + " skipped: " + e.getMessage());
            }
        }
        Logger.info("Loaded " + loaded + " incidents from " + path);
        return loaded;
    }

    private RescueIncident parseIncident(String line) throws RescueException {
        String[] fields = line.split(",", -1);
        if (fields.length != INCIDENT_FIELDS) {
            throw new InvalidCsvDataException("expected " + INCIDENT_FIELDS + " columns but found " + fields.length);
        }
        AnimalCategory category = Animal.parseCategory(fields[1]);
        boolean trait = parseBoolean(fields[2], "animal trait");
        Animal animal = Animal.create(category, trait);
        int count = parseInt(fields[3], "animal count");
        Condition condition = (Condition) findByName(Condition.values(), fields[4], "condition");
        LocationType locationType = (LocationType) findByName(LocationType.values(), fields[6], "location type");
        Location location = new Location(fields[5], locationType);
        boolean danger = parseBoolean(fields[7], "immediate danger");
        List<Equipment> equipment = parseEquipmentList(fields[8]);
        List<RescueSkill> skills = parseSkillList(fields[9]);
        Reporter reporter = new Reporter(fields[10], fields[11]);
        int score = parseInt(fields[12], "priority score");
        PriorityLevel level = (PriorityLevel) findByName(PriorityLevel.values(), fields[13], "priority level");
        IncidentStatus status = (IncidentStatus) findByName(IncidentStatus.values(), fields[14], "incident status");

        RescueIncident incident = new RescueIncident(fields[0], animal, count, condition,
                location, danger, equipment, skills, reporter);
        incident.setPriority(score, level);
        incident.setStatus(status);
        incident.setAssignedTeamId(fields[15]);
        return incident;
    }

    public void saveIncidents(String path, List<RescueIncident> incidents) throws RescueFileException {
        List<String> lines = new ArrayList<String>();
        lines.add(INCIDENTS_HEADER);
        for (int i = 0; i < incidents.size(); i++) {
            lines.add(incidents.get(i).toCsvLine());
        }
        writeAllLines(path, lines);
        Logger.info("Saved " + incidents.size() + " incidents to " + path);
    }

    public void saveTeams(String path, List<RescueTeam> teams) throws RescueFileException {
        List<String> lines = new ArrayList<String>();
        lines.add(TEAMS_HEADER);
        for (int i = 0; i < teams.size(); i++) {
            lines.add(teams.get(i).toCsvLine());
        }
        writeAllLines(path, lines);
        Logger.info("Saved " + teams.size() + " teams to " + path);
    }

    public void generateReport(String path, IncidentManager incidentManager) throws RescueFileException {
        List<RescueIncident> completed = incidentManager.getByStatus(IncidentStatus.COMPLETED);
        List<RescueIncident> pending = new ArrayList<RescueIncident>();
        pending.addAll(incidentManager.getByStatus(IncidentStatus.REPORTED));
        pending.addAll(incidentManager.getByStatus(IncidentStatus.PENDING_ASSIGNMENT));
        List<RescueIncident> active = new ArrayList<RescueIncident>();
        active.addAll(incidentManager.getByStatus(IncidentStatus.ASSIGNED));
        active.addAll(incidentManager.getByStatus(IncidentStatus.IN_PROGRESS));
        List<RescueIncident> cancelled = incidentManager.getByStatus(IncidentStatus.CANCELLED);

        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<String> lines = new ArrayList<String>();
        lines.add("URBAN WILDLIFE RESCUE - INCIDENT REPORT");
        lines.add("Generated: " + LocalDateTime.now().format(format));
        lines.add("");
        lines.add("Total incidents: " + incidentManager.size());
        lines.add("Completed: " + completed.size() + "   Pending: " + pending.size()
                + "   Active: " + active.size() + "   Cancelled: " + cancelled.size());
        lines.add("");
        addSection(lines, "COMPLETED INCIDENTS", completed);
        addSection(lines, "PENDING INCIDENTS (waiting for a team)", pending);
        addSection(lines, "ACTIVE INCIDENTS (assigned or in progress)", active);
        addSection(lines, "CANCELLED INCIDENTS", cancelled);
        writeAllLines(path, lines);
        Logger.info("Report written to " + path);
    }

    private void addSection(List<String> lines, String title, List<RescueIncident> incidents) {
        lines.add(title);
        lines.add("------------------------------------------------------------");
        if (incidents.isEmpty()) {
            lines.add("(none)");
        }
        for (int i = 0; i < incidents.size(); i++) {
            lines.add(incidents.get(i).toSummaryLine());
        }
        lines.add("");
    }

    private List<String> readAllLines(String path) throws RescueFileException {
        List<String> lines = new ArrayList<String>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(path));
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        } catch (IOException e) {
            Logger.error("Could not read " + path + ": " + e.getMessage());
            throw new RescueFileException("Could not read file '" + path + "': " + e.getMessage(), e);
        } finally {
            closeQuietly(reader);
        }
        return lines;
    }

    private void writeAllLines(String path, List<String> lines) throws RescueFileException {
        BufferedWriter writer = null;
        try {
            File file = new File(path);
            File folder = file.getParentFile();
            if (folder != null && !folder.exists()) {
                folder.mkdirs();
            }
            writer = new BufferedWriter(new FileWriter(file));
            for (int i = 0; i < lines.size(); i++) {
                writer.write(lines.get(i));
                writer.newLine();
            }
        } catch (IOException e) {
            Logger.error("Could not write " + path + ": " + e.getMessage());
            throw new RescueFileException("Could not write file '" + path + "': " + e.getMessage(), e);
        } finally {
            closeQuietly(writer);
        }
    }

    private void closeQuietly(java.io.Closeable item) {
        if (item != null) {
            try {
                item.close();
            } catch (IOException e) {
                // Ignore
            }
        }
    }

    private void addWarning(String message) {
        warnings.add(message);
        Logger.error(message);
    }

    private int parseInt(String text, String what) throws InvalidCsvDataException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidCsvDataException("invalid number for " + what + ": '" + text + "'");
        }
    }

    private boolean parseBoolean(String text, String what) throws InvalidCsvDataException {
        String clean = text.trim().toLowerCase();
        if (clean.equals("true")) {
            return true;
        }
        if (clean.equals("false")) {
            return false;
        }
        throw new InvalidCsvDataException("invalid true/false for " + what + ": '" + text + "'");
    }

    private Object findByName(Object[] choices, String text, String what)
            throws InvalidCsvDataException {
        String wanted = text.trim().toUpperCase();
        for (int i = 0; i < choices.length; i++) {
            if (choices[i].toString().equals(wanted)) {
                return choices[i];
            }
        }
        throw new InvalidCsvDataException("invalid " + what + ": '" + text + "'");
    }

    private List<AnimalCategory> parseCategoryList(String field) throws InvalidCsvDataException {
        List<AnimalCategory> result = new ArrayList<AnimalCategory>();
        List<String> parts = CsvText.splitItems(field);
        for (int i = 0; i < parts.size(); i++) {
            result.add((AnimalCategory) findByName(AnimalCategory.values(), parts.get(i), "animal category"));
        }
        return result;
    }

    private List<RescueSkill> parseSkillList(String field) throws InvalidCsvDataException {
        List<RescueSkill> result = new ArrayList<RescueSkill>();
        List<String> parts = CsvText.splitItems(field);
        for (int i = 0; i < parts.size(); i++) {
            result.add((RescueSkill) findByName(RescueSkill.values(), parts.get(i), "skill"));
        }
        return result;
    }

    private List<Equipment> parseEquipmentList(String field) throws InvalidCsvDataException {
        List<Equipment> result = new ArrayList<Equipment>();
        List<String> parts = CsvText.splitItems(field);
        for (int i = 0; i < parts.size(); i++) {
            result.add((Equipment) findByName(Equipment.values(), parts.get(i), "equipment"));
        }
        return result;
    }
}
