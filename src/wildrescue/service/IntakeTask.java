package wildrescue.service;

import wildrescue.exception.RescueException;
import wildrescue.model.Animal;
import wildrescue.model.AnimalCategory;
import wildrescue.model.Condition;
import wildrescue.model.Location;
import wildrescue.model.LocationType;
import wildrescue.model.Reporter;
import wildrescue.model.RescueIncident;
import wildrescue.util.Logger;

// Report intake task
public class IntakeTask implements Runnable {
    private final int number;
    private final IncidentManager manager;
    private final PriorityCalculator calculator;
    private boolean added = false;

    public IntakeTask(int number, IncidentManager manager, PriorityCalculator calculator) {
        this.number = number;
        this.manager = manager;
        this.calculator = calculator;
    }

    @Override
    public void run() {
        try {
            AnimalCategory[] categories = AnimalCategory.values();
            Condition[] conditions = Condition.values();
            LocationType[] types = LocationType.values();

            Animal animal = Animal.create(categories[number % categories.length], number % 2 == 0);
            Location location = new Location("Simulated call location " + number,
                    types[number % types.length]);
            Reporter reporter = new Reporter("Caller " + number, "07700" + String.format("%05d", number));
            String id = manager.generateNextId();
            RescueIncident incident = new RescueIncident(id, animal, 1 + number % 4,
                    conditions[number % conditions.length], location, number % 3 == 0, reporter);
            calculator.assessPriority(incident);
            manager.addIncident(incident);
            added = true;
        } catch (RescueException e) {
            Logger.error("Simulated report " + number + " failed: " + e.getMessage());
        }
    }

    public boolean wasAdded() {
        return added;
    }
}
