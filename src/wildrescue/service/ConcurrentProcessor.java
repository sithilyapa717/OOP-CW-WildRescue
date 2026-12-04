package wildrescue.service;

import java.util.ArrayList;
import java.util.List;

import wildrescue.model.RescueIncident;
import wildrescue.model.RescueTeam;

// Thread coordinator
public class ConcurrentProcessor {
    public List<String> calculatePriorities(List<RescueIncident> incidents, PriorityCalculator calculator) {
        List<PriorityTask> tasks = new ArrayList<PriorityTask>();
        List<Thread> threads = new ArrayList<Thread>();
        for (int i = 0; i < incidents.size(); i++) {
            PriorityTask task = new PriorityTask(incidents.get(i), calculator);
            tasks.add(task);
            threads.add(new Thread(task));
        }
        startAll(threads);
        joinAll(threads);

        List<String> errors = new ArrayList<String>();
        for (int i = 0; i < tasks.size(); i++) {
            if (!tasks.get(i).getErrorMessage().isEmpty()) {
                errors.add(tasks.get(i).getErrorMessage());
            }
        }
        return errors;
    }

    public List<TeamSearchTask> searchTeams(List<RescueIncident> pending, List<RescueTeam> teams,
                                            TeamMatcher matcher) {
        List<TeamSearchTask> tasks = new ArrayList<TeamSearchTask>();
        List<Thread> threads = new ArrayList<Thread>();
        for (int i = 0; i < pending.size(); i++) {
            TeamSearchTask task = new TeamSearchTask(pending.get(i), teams, matcher);
            tasks.add(task);
            threads.add(new Thread(task));
        }
        startAll(threads);
        joinAll(threads);
        return tasks;
    }

    public int simulateIncomingReports(int count, IncidentManager manager, PriorityCalculator calculator) {
        List<IntakeTask> tasks = new ArrayList<IntakeTask>();
        List<Thread> threads = new ArrayList<Thread>();
        for (int i = 0; i < count; i++) {
            IntakeTask task = new IntakeTask(i + 1, manager, calculator);
            tasks.add(task);
            threads.add(new Thread(task));
        }
        startAll(threads);
        joinAll(threads);

        int added = 0;
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).wasAdded()) {
                added++;
            }
        }
        return added;
    }

    private void startAll(List<Thread> threads) {
        for (int i = 0; i < threads.size(); i++) {
            threads.get(i).start();
        }
    }

    private void joinAll(List<Thread> threads) {
        for (int i = 0; i < threads.size(); i++) {
            try {
                threads.get(i).join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
