package wildrescue.model;

import java.util.ArrayList;
import java.util.List;

import wildrescue.exception.InvalidTeamException;
import wildrescue.exception.TeamUnavailableException;
import wildrescue.util.CsvText;

// Rescue team
public class RescueTeam implements CsvConvertible {
    private final String teamId;
    private final List<String> members;
    private final List<AnimalCategory> categories;
    private final List<RescueSkill> skills;
    private final List<Equipment> equipment;
    private final int maxIncidents;
    private int currentIncidents;
    private TeamStatus status;

    public RescueTeam(String teamId, List<String> members, List<AnimalCategory> categories,
                      List<RescueSkill> skills, List<Equipment> equipment,
                      int maxIncidents, TeamStatus status) throws InvalidTeamException {
        if (teamId == null || teamId.trim().isEmpty()) {
            throw new InvalidTeamException("The team ID is missing.");
        }
        if (members == null || members.isEmpty()) {
            throw new InvalidTeamException("Team " + teamId + " needs at least one member.");
        }
        if (categories == null || categories.isEmpty()) {
            throw new InvalidTeamException("Team " + teamId + " must handle at least one animal category.");
        }
        if (maxIncidents < 1) {
            throw new InvalidTeamException("Team " + teamId + " must be able to handle at least 1 incident.");
        }
        if (status == null) {
            throw new InvalidTeamException("Team " + teamId + " has no status.");
        }
        this.teamId = teamId.trim();
        this.members = new ArrayList<String>(members);
        this.categories = new ArrayList<AnimalCategory>(categories);
        this.skills = new ArrayList<RescueSkill>();
        if (skills != null) {
            this.skills.addAll(skills);
        }
        this.equipment = new ArrayList<Equipment>();
        if (equipment != null) {
            this.equipment.addAll(equipment);
        }
        this.maxIncidents = maxIncidents;
        this.currentIncidents = 0;
        this.status = status;
        refreshStatus();
    }

    public RescueTeam(String teamId, List<String> members, List<AnimalCategory> categories,
                      List<RescueSkill> skills, List<Equipment> equipment,
                      int maxIncidents) throws InvalidTeamException {
        this(teamId, members, categories, skills, equipment, maxIncidents, TeamStatus.AVAILABLE);
    }

    public String getTeamId() {
        return teamId;
    }

    public List<String> getMembers() {
        return new ArrayList<String>(members);
    }

    public List<AnimalCategory> getCategories() {
        return new ArrayList<AnimalCategory>(categories);
    }

    public List<RescueSkill> getSkills() {
        return new ArrayList<RescueSkill>(skills);
    }

    public List<Equipment> getEquipment() {
        return new ArrayList<Equipment>(equipment);
    }

    public int getMaxIncidents() {
        return maxIncidents;
    }

    public synchronized int getCurrentIncidents() {
        return currentIncidents;
    }

    public synchronized TeamStatus getStatus() {
        return status;
    }

    public synchronized void setStatus(TeamStatus newStatus) {
        if (newStatus != null) {
            this.status = newStatus;
            refreshStatus();
        }
    }

    public synchronized void setCurrentIncidents(int count) throws InvalidTeamException {
        if (count < 0 || count > maxIncidents) {
            throw new InvalidTeamException("Team " + teamId + " has an impossible workload: " + count);
        }
        this.currentIncidents = count;
        refreshStatus();
    }

    public boolean canHandle(AnimalCategory category) {
        return categories.contains(category);
    }

    public boolean hasAllEquipment(List<Equipment> required) {
        return getMissingEquipment(required).isEmpty();
    }

    public List<Equipment> getMissingEquipment(List<Equipment> required) {
        List<Equipment> missing = new ArrayList<Equipment>();
        for (int i = 0; i < required.size(); i++) {
            if (!equipment.contains(required.get(i))) {
                missing.add(required.get(i));
            }
        }
        return missing;
    }

    public boolean hasAllSkills(List<RescueSkill> required) {
        for (int i = 0; i < required.size(); i++) {
            if (!skills.contains(required.get(i))) {
                return false;
            }
        }
        return true;
    }

    public synchronized boolean canTakeMoreWork() {
        return status != TeamStatus.UNAVAILABLE && currentIncidents < maxIncidents;
    }

    public synchronized void addIncident() throws TeamUnavailableException {
        if (status == TeamStatus.UNAVAILABLE) {
            throw new TeamUnavailableException("Team " + teamId + " is unavailable (off duty).");
        }
        if (currentIncidents >= maxIncidents) {
            throw new TeamUnavailableException("Team " + teamId + " is already at its maximum of "
                    + maxIncidents + " incidents.");
        }
        currentIncidents++;
        refreshStatus();
    }

    public synchronized void finishIncident() {
        if (currentIncidents > 0) {
            currentIncidents--;
        }
        refreshStatus();
    }

    private void refreshStatus() {
        if (status == TeamStatus.UNAVAILABLE) {
            return;
        }
        if (currentIncidents >= maxIncidents) {
            status = TeamStatus.ASSIGNED;
        } else {
            status = TeamStatus.AVAILABLE;
        }
    }

    @Override
    public synchronized String toCsvLine() {
        StringBuilder line = new StringBuilder();
        line.append(teamId).append(",");
        line.append(CsvText.joinStrings(members)).append(",");
        line.append(CsvText.joinNames(categories.toArray())).append(",");
        line.append(CsvText.joinNames(skills.toArray())).append(",");
        line.append(CsvText.joinNames(equipment.toArray())).append(",");
        line.append(status.name()).append(",");
        line.append(maxIncidents).append(",");
        line.append(currentIncidents);
        return line.toString();
    }

    public synchronized String toSummaryLine() {
        return String.format("%-8s %-12s workload %d/%d  handles %s",
                teamId, status.getDisplayName(), currentIncidents, maxIncidents, categories);
    }

    public synchronized String toDetailText() {
        StringBuilder text = new StringBuilder();
        text.append("Team ID    : ").append(teamId).append("\n");
        text.append("Members    : ").append(members).append("\n");
        text.append("Handles    : ").append(categories).append("\n");
        text.append("Skills     : ").append(skills).append("\n");
        text.append("Equipment  : ").append(equipment).append("\n");
        text.append("Status     : ").append(status.getDisplayName()).append("\n");
        text.append("Workload   : ").append(currentIncidents).append(" of ").append(maxIncidents);
        return text.toString();
    }

    @Override
    public String toString() {
        return toSummaryLine();
    }
}
