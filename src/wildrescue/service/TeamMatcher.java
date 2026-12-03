package wildrescue.service;

import java.util.ArrayList;
import java.util.List;

import wildrescue.model.Equipment;
import wildrescue.model.RescueIncident;
import wildrescue.model.RescueTeam;
import wildrescue.model.TeamStatus;

// Team matching
public class TeamMatcher {
    public String getRejectionReason(RescueIncident incident, RescueTeam team) {
        if (team.getStatus() == TeamStatus.UNAVAILABLE) {
            return "team is unavailable (off duty)";
        }
        if (!team.canTakeMoreWork()) {
            return "team is at its maximum workload";
        }
        if (!team.canHandle(incident.getAnimal().getCategory())) {
            return "team does not handle " + incident.getAnimal().getCategory().getDisplayName() + " incidents";
        }
        List<Equipment> missing = team.getMissingEquipment(incident.getRequiredEquipment());
        if (!missing.isEmpty()) {
            return "team lacks equipment " + missing;
        }
        if (!team.hasAllSkills(incident.getRequiredSkills())) {
            return "team lacks a required skill";
        }
        return null;
    }

    public List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> allTeams) {
        List<RescueTeam> suitable = new ArrayList<RescueTeam>();
        for (int i = 0; i < allTeams.size(); i++) {
            if (getRejectionReason(incident, allTeams.get(i)) == null) {
                suitable.add(allTeams.get(i));
            }
        }

        for (int i = 1; i < suitable.size(); i++) {
            RescueTeam current = suitable.get(i);
            int j = i - 1;
            while (j >= 0 && isBetter(current, suitable.get(j))) {
                suitable.set(j + 1, suitable.get(j));
                j--;
            }
            suitable.set(j + 1, current);
        }
        return suitable;
    }

    private boolean isBetter(RescueTeam a, RescueTeam b) {
        if (a.getCurrentIncidents() != b.getCurrentIncidents()) {
            return a.getCurrentIncidents() < b.getCurrentIncidents();
        }
        return a.getTeamId().compareTo(b.getTeamId()) < 0;
    }
}
