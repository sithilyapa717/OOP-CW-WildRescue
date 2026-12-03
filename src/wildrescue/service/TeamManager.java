package wildrescue.service;

import java.util.ArrayList;
import java.util.List;

import wildrescue.exception.InvalidTeamException;
import wildrescue.model.RescueTeam;

// Team store
public class TeamManager {
    private final List<RescueTeam> teams = new ArrayList<RescueTeam>();

    public synchronized void addTeam(RescueTeam team) throws InvalidTeamException {
        if (findById(team.getTeamId()) != null) {
            throw new InvalidTeamException("Team ID " + team.getTeamId() + " already exists.");
        }
        teams.add(team);
    }

    public synchronized RescueTeam findById(String teamId) {
        if (teamId == null) {
            return null;
        }
        for (int i = 0; i < teams.size(); i++) {
            if (teams.get(i).getTeamId().equalsIgnoreCase(teamId.trim())) {
                return teams.get(i);
            }
        }
        return null;
    }

    public synchronized List<RescueTeam> getAll() {
        return new ArrayList<RescueTeam>(teams);
    }

    public synchronized int size() {
        return teams.size();
    }
}
