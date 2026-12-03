package wildrescue.service;

import wildrescue.exception.InvalidPriorityException;
import wildrescue.model.RescueIncident;
import wildrescue.util.Logger;

// Priority thread task
public class PriorityTask implements Runnable {
    private final RescueIncident incident;
    private final PriorityCalculator calculator;
    private String errorMessage = "";

    public PriorityTask(RescueIncident incident, PriorityCalculator calculator) {
        this.incident = incident;
        this.calculator = calculator;
    }

    @Override
    public void run() {
        try {
            calculator.assessPriority(incident);
        } catch (InvalidPriorityException e) {
            errorMessage = e.getMessage();
            Logger.error("Priority failed for " + incident.getIncidentId() + ": " + e.getMessage());
        }
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
