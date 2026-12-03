package wildrescue.service;

import java.util.ArrayList;
import java.util.List;

import wildrescue.model.RescueIncident;
import wildrescue.model.RescueTeam;

// Team search task
public class TeamSearchTask implements Runnable {
    private final RescueIncident incident;
    private final List<RescueTeam> teams;
    private final TeamMatcher matcher;
    private List<RescueTeam> result = new ArrayList<RescueTeam>();

    public TeamSearchTask(RescueIncident incident, List<RescueTeam> teams, TeamMatcher matcher) {
        this.incident = incident;
        this.teams = teams;
        this.matcher = matcher;
    }

    @Override
    public void run() {
        result = matcher.findSuitableTeams(incident, teams);
    }

    public RescueIncident getIncident() {
        return incident;
    }

    public List<RescueTeam> getResult() {
        return result;
    }
}
