package wildrescue.service;

import java.util.List;

import wildrescue.exception.InvalidTeamException;
import wildrescue.exception.MissingEquipmentException;
import wildrescue.exception.RescueException;
import wildrescue.exception.TeamUnavailableException;
import wildrescue.model.Equipment;
import wildrescue.model.IncidentStatus;
import wildrescue.model.RescueIncident;
import wildrescue.model.RescueTeam;
import wildrescue.util.Logger;

// Team assignment
public class AssignmentService {
    private final TeamManager teamManager;

    public AssignmentService(TeamManager teamManager) {
        this.teamManager = teamManager;
    }

    public synchronized void assign(RescueIncident incident, RescueTeam team) throws RescueException {
        IncidentStatus status = incident.getStatus();
        if (status != IncidentStatus.REPORTED && status != IncidentStatus.PENDING_ASSIGNMENT) {
            throw new RescueException("Incident " + incident.getIncidentId() + " is "
                    + status.getDisplayName() + " and cannot be assigned.");
        }
        if (!team.canTakeMoreWork()) {
            throw new TeamUnavailableException("Team " + team.getTeamId()
                    + " is unavailable or already at its maximum workload.");
        }
        if (!team.canHandle(incident.getAnimal().getCategory())) {
            throw new InvalidTeamException("Team " + team.getTeamId() + " does not handle "
                    + incident.getAnimal().getCategory().getDisplayName() + " incidents.");
        }
        List<Equipment> missing = team.getMissingEquipment(incident.getRequiredEquipment());
        if (!missing.isEmpty()) {
            throw new MissingEquipmentException("Team " + team.getTeamId()
                    + " lacks the required equipment: " + missing);
        }
        if (!team.hasAllSkills(incident.getRequiredSkills())) {
            throw new InvalidTeamException("Team " + team.getTeamId() + " lacks a required skill.");
        }
        team.addIncident();
        incident.setAssignedTeamId(team.getTeamId());
        incident.setStatus(IncidentStatus.ASSIGNED);
        Logger.info("Assigned team " + team.getTeamId() + " to incident " + incident.getIncidentId());
    }

    public void holdAsPending(RescueIncident incident) {
        incident.setStatus(IncidentStatus.PENDING_ASSIGNMENT);
        Logger.info("Incident " + incident.getIncidentId() + " is pending assignment.");
    }

    public boolean isValidTransition(IncidentStatus from, IncidentStatus to) {
        switch (from) {
            case REPORTED:
                return to == IncidentStatus.PENDING_ASSIGNMENT || to == IncidentStatus.ASSIGNED
                        || to == IncidentStatus.CANCELLED;
            case PENDING_ASSIGNMENT:
                return to == IncidentStatus.ASSIGNED || to == IncidentStatus.CANCELLED;
            case ASSIGNED:
                return to == IncidentStatus.IN_PROGRESS || to == IncidentStatus.CANCELLED;
            case IN_PROGRESS:
                return to == IncidentStatus.COMPLETED || to == IncidentStatus.CANCELLED;
            default:
                return false;
        }
    }

    public synchronized void updateStatus(RescueIncident incident, IncidentStatus newStatus) throws RescueException {
        IncidentStatus oldStatus = incident.getStatus();
        if (!isValidTransition(oldStatus, newStatus)) {
            throw new RescueException("An incident cannot go from " + oldStatus.getDisplayName()
                    + " to " + newStatus.getDisplayName() + ".");
        }
        boolean finishing = newStatus == IncidentStatus.COMPLETED || newStatus == IncidentStatus.CANCELLED;
        if (finishing && !incident.getAssignedTeamId().isEmpty()) {
            RescueTeam team = teamManager.findById(incident.getAssignedTeamId());
            if (team != null) {
                team.finishIncident();
            }
        }
        incident.setStatus(newStatus);
        Logger.info("Incident " + incident.getIncidentId() + " changed from "
                + oldStatus.getDisplayName() + " to " + newStatus.getDisplayName());
    }
}
