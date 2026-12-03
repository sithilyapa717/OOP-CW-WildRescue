package wildrescue.service;

import wildrescue.exception.InvalidPriorityException;
import wildrescue.model.Condition;
import wildrescue.model.LocationType;
import wildrescue.model.PriorityLevel;
import wildrescue.model.RescueIncident;

// Priority calculator
public class PriorityCalculator {
    public static final int CRITICAL_MIN = 80;
    public static final int HIGH_MIN = 55;
    public static final int MEDIUM_MIN = 30;

    public int calculateScore(RescueIncident incident) throws InvalidPriorityException {
        if (incident == null) {
            throw new InvalidPriorityException("There is no incident to assess.");
        }
        if (incident.getAnimalCount() < 1) {
            throw new InvalidPriorityException("Incident " + incident.getIncidentId()
                    + " has an invalid animal count.");
        }
        int score = 0;
        score = score + conditionPoints(incident.getCondition());
        score = score + dangerPoints(incident.isImmediateDanger());
        score = score + countPoints(incident.getAnimalCount());
        score = score + locationPoints(incident.getLocation().getType());
        score = score + incident.getAnimal().getHandlingRisk();
        if (score > 100) {
            score = 100;
        }
        return score;
    }

    public PriorityLevel levelForScore(int score) throws InvalidPriorityException {
        if (score < 0 || score > 100) {
            throw new InvalidPriorityException("A priority score must be between 0 and 100, not " + score + ".");
        }
        if (score >= CRITICAL_MIN) {
            return PriorityLevel.CRITICAL;
        }
        if (score >= HIGH_MIN) {
            return PriorityLevel.HIGH;
        }
        if (score >= MEDIUM_MIN) {
            return PriorityLevel.MEDIUM;
        }
        return PriorityLevel.LOW;
    }

    public void assessPriority(RescueIncident incident) throws InvalidPriorityException {
        int score = calculateScore(incident);
        PriorityLevel level = levelForScore(score);
        incident.setPriority(score, level);
    }

    private int conditionPoints(Condition condition) {
        switch (condition) {
            case INJURED:
                return 30;
            case TRAPPED:
                return 25;
            case ABANDONED:
                return 15;
            default:
                return 12;
        }
    }

    private int dangerPoints(boolean immediateDanger) {
        if (immediateDanger) {
            return 30;
        }
        return 0;
    }

    private int countPoints(int count) {
        if (count >= 5) {
            return 20;
        }
        if (count >= 2) {
            return 12;
        }
        return 5;
    }

    private int locationPoints(LocationType type) {
        switch (type) {
            case ROAD:
                return 20;
            case WATER:
                return 18;
            case ROOFTOP:
                return 15;
            case DRAIN:
                return 15;
            case TREE:
                return 10;
            default:
                return 4;
        }
    }
}
