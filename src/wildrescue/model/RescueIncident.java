package wildrescue.model;

import java.util.ArrayList;
import java.util.List;

import wildrescue.exception.InvalidPriorityException;
import wildrescue.util.CsvText;

// Rescue incident
public class RescueIncident implements Comparable<RescueIncident>, CsvConvertible {
    private final String incidentId;
    private final Animal animal;
    private int animalCount;
    private final Condition condition;
    private final Location location;
    private final boolean immediateDanger;
    private final List<Equipment> requiredEquipment;
    private final List<RescueSkill> requiredSkills;
    private final Reporter reporter;

    private int priorityScore;
    private PriorityLevel priorityLevel;
    private IncidentStatus status;
    private String assignedTeamId;

    public RescueIncident(String incidentId, Animal animal, int animalCount,
                          Condition condition, Location location, boolean immediateDanger,
                          List<Equipment> requiredEquipment, List<RescueSkill> requiredSkills,
                          Reporter reporter) throws InvalidPriorityException {
        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new InvalidPriorityException("The incident ID is missing.");
        }
        if (animal == null || condition == null || location == null || reporter == null) {
            throw new InvalidPriorityException("Animal, condition, location and reporter are all required.");
        }
        this.incidentId = incidentId.trim();
        this.animal = animal;
        setAnimalCount(animalCount);
        this.condition = condition;
        this.location = location;
        this.immediateDanger = immediateDanger;
        this.requiredEquipment = new ArrayList<Equipment>();
        if (requiredEquipment != null) {
            this.requiredEquipment.addAll(requiredEquipment);
        }
        this.requiredSkills = new ArrayList<RescueSkill>();
        if (requiredSkills != null) {
            this.requiredSkills.addAll(requiredSkills);
        }
        this.reporter = reporter;
        this.priorityScore = 0;
        this.priorityLevel = PriorityLevel.LOW;
        this.status = IncidentStatus.REPORTED;
        this.assignedTeamId = "";
    }

    public RescueIncident(String incidentId, Animal animal, int animalCount,
                          Condition condition, Location location, boolean immediateDanger,
                          Reporter reporter) throws InvalidPriorityException {
        this(incidentId, animal, animalCount, condition, location, immediateDanger,
                null, null, reporter);
    }

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public int getAnimalCount() {
        return animalCount;
    }

    public void setAnimalCount(int animalCount) throws InvalidPriorityException {
        if (animalCount < 1) {
            throw new InvalidPriorityException("The number of animals must be at least 1.");
        }
        this.animalCount = animalCount;
    }

    public Condition getCondition() {
        return condition;
    }

    public Location getLocation() {
        return location;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public List<Equipment> getRequiredEquipment() {
        return new ArrayList<Equipment>(requiredEquipment);
    }

    public List<RescueSkill> getRequiredSkills() {
        return new ArrayList<RescueSkill>(requiredSkills);
    }

    public Reporter getReporter() {
        return reporter;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public synchronized void setPriority(int score, PriorityLevel level) throws InvalidPriorityException {
        if (score < 0 || score > 100) {
            throw new InvalidPriorityException("A priority score must be between 0 and 100, not " + score + ".");
        }
        if (level == null) {
            throw new InvalidPriorityException("The priority level is missing.");
        }
        this.priorityScore = score;
        this.priorityLevel = level;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        if (status != null) {
            this.status = status;
        }
    }

    public String getAssignedTeamId() {
        return assignedTeamId;
    }

    public void setAssignedTeamId(String teamId) {
        if (teamId == null) {
            this.assignedTeamId = "";
        } else {
            this.assignedTeamId = teamId.trim();
        }
    }

    @Override
    public int compareTo(RescueIncident other) {
        int byLevel = this.priorityLevel.ordinal() - other.priorityLevel.ordinal();
        if (byLevel != 0) {
            return byLevel;
        }
        int byScore = other.priorityScore - this.priorityScore;
        if (byScore != 0) {
            return byScore;
        }
        return this.incidentId.compareTo(other.incidentId);
    }

    @Override
    public String toCsvLine() {
        StringBuilder line = new StringBuilder();
        line.append(incidentId).append(",");
        line.append(animal.getCategory().name()).append(",");
        line.append(animal.getTraitValue()).append(",");
        line.append(animalCount).append(",");
        line.append(condition.name()).append(",");
        line.append(location.getDescription()).append(",");
        line.append(location.getType().name()).append(",");
        line.append(immediateDanger).append(",");
        line.append(CsvText.joinNames(requiredEquipment.toArray())).append(",");
        line.append(CsvText.joinNames(requiredSkills.toArray())).append(",");
        line.append(reporter.getName()).append(",");
        line.append(reporter.getPhone()).append(",");
        line.append(priorityScore).append(",");
        line.append(priorityLevel.name()).append(",");
        line.append(status.name()).append(",");
        line.append(assignedTeamId);
        return line.toString();
    }

    public String toSummaryLine() {
        String team = assignedTeamId;
        if (team.isEmpty()) {
            team = "none";
        }
        return String.format("%-8s %-9s score %3d  %-18s %-7s x%d  %-14s team: %s",
                incidentId, priorityLevel.getDisplayName(), priorityScore,
                status.getDisplayName(), animal.getCategory().getDisplayName(),
                animalCount, condition.getDisplayName(), team);
    }

    public String toDetailText() {
        StringBuilder text = new StringBuilder();
        text.append("Incident ID      : ").append(incidentId).append("\n");
        text.append("Animal           : ").append(animal.describe()).append("\n");
        text.append("Number of animals: ").append(animalCount).append("\n");
        text.append("Condition        : ").append(condition.getDisplayName()).append("\n");
        text.append("Location         : ").append(location).append("\n");
        text.append("Immediate danger : ").append(immediateDanger ? "Yes" : "No").append("\n");
        text.append("Needs equipment  : ").append(requiredEquipment).append("\n");
        text.append("Needs skills     : ").append(requiredSkills).append("\n");
        text.append("Reporter         : ").append(reporter).append("\n");
        text.append("Priority         : ").append(priorityLevel.getDisplayName())
                .append(" (score ").append(priorityScore).append(")\n");
        text.append("Status           : ").append(status.getDisplayName()).append("\n");
        String team = assignedTeamId;
        if (team.isEmpty()) {
            team = "none";
        }
        text.append("Assigned team    : ").append(team);
        return text.toString();
    }

    @Override
    public String toString() {
        return toSummaryLine();
    }
}
