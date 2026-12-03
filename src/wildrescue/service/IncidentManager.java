package wildrescue.service;

import java.util.ArrayList;
import java.util.List;

import wildrescue.exception.DuplicateIncidentException;
import wildrescue.model.IncidentStatus;
import wildrescue.model.RescueIncident;

// Incident store
public class IncidentManager {
    private final List<RescueIncident> incidents = new ArrayList<RescueIncident>();
    private int nextNumber = 1;

    public synchronized void addIncident(RescueIncident incident) throws DuplicateIncidentException {
        if (findById(incident.getIncidentId()) != null) {
            throw new DuplicateIncidentException("Incident ID " + incident.getIncidentId()
                    + " already exists.");
        }
        incidents.add(incident);
        keepCounterAhead(incident.getIncidentId());
    }

    public synchronized RescueIncident findById(String incidentId) {
        if (incidentId == null) {
            return null;
        }
        for (int i = 0; i < incidents.size(); i++) {
            if (incidents.get(i).getIncidentId().equalsIgnoreCase(incidentId.trim())) {
                return incidents.get(i);
            }
        }
        return null;
    }

    public synchronized String generateNextId() {
        String id = String.format("INC-%03d", nextNumber);
        while (findById(id) != null) {
            nextNumber++;
            id = String.format("INC-%03d", nextNumber);
        }
        nextNumber++;
        return id;
    }

    public synchronized List<RescueIncident> getAll() {
        return new ArrayList<RescueIncident>(incidents);
    }

    public synchronized int size() {
        return incidents.size();
    }

    public synchronized List<RescueIncident> getSortedByPriority() {
        List<RescueIncident> sorted = new ArrayList<RescueIncident>(incidents);

        for (int i = 1; i < sorted.size(); i++) {
            RescueIncident current = sorted.get(i);
            int j = i - 1;
            while (j >= 0 && current.compareTo(sorted.get(j)) < 0) {
                sorted.set(j + 1, sorted.get(j));
                j--;
            }
            sorted.set(j + 1, current);
        }
        return sorted;
    }

    public synchronized List<RescueIncident> getWaitingForTeam() {
        List<RescueIncident> waiting = new ArrayList<RescueIncident>();
        List<RescueIncident> sorted = getSortedByPriority();
        for (int i = 0; i < sorted.size(); i++) {
            IncidentStatus status = sorted.get(i).getStatus();
            if (status == IncidentStatus.REPORTED || status == IncidentStatus.PENDING_ASSIGNMENT) {
                waiting.add(sorted.get(i));
            }
        }
        return waiting;
    }

    public synchronized List<RescueIncident> getByStatus(IncidentStatus wanted) {
        List<RescueIncident> found = new ArrayList<RescueIncident>();
        List<RescueIncident> sorted = getSortedByPriority();
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i).getStatus() == wanted) {
                found.add(sorted.get(i));
            }
        }
        return found;
    }

    private void keepCounterAhead(String id) {
        if (id.toUpperCase().startsWith("INC-")) {
            try {
                int number = Integer.parseInt(id.substring(4));
                if (number >= nextNumber) {
                    nextNumber = number + 1;
                }
            } catch (NumberFormatException e) {
                // Ignore
            }
        }
    }
}
