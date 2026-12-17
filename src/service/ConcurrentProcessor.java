
package service;

import model.PriorityLevel;
import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ConcurrentProcessor {

    private final PriorityCalculator priorityCalculator =
            new PriorityCalculator();

    private final TeamMatcher teamMatcher =
            new TeamMatcher();

    private int getThreadCount(int taskCount) {
        return Math.max(1, Math.min(4, taskCount));
    }

    // B: Calculate priorities concurrently
    public void calculatePrioritiesConcurrently(
            List<RescueIncident> incidents) {

        if (incidents == null || incidents.isEmpty()) {
            System.out.println("No incidents to process.");
            return;
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(getThreadCount(incidents.size()));

        try {
            List<Future<?>> futures = new ArrayList<>();

            for (RescueIncident incident : incidents) {

                futures.add(executor.submit(() -> {

                    PriorityLevel priority =
                            priorityCalculator.calculatePriority(incident);

                    incident.setPriority(priority);

                    System.out.println(
                            "[PRIORITY] Incident: "
                                    + incident.getIncidentId()
                                    + " | Priority: " + priority
                                    + " | Thread: "
                                    + Thread.currentThread().getName()
                    );
                }));
            }

            for (Future<?> future : futures) {
                future.get();
            }

            System.out.println(
                    "All incident priorities calculated successfully."
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Priority processing was interrupted.");

        } catch (ExecutionException e) {
            System.out.println(
                    "Priority processing error: " + e.getCause().getMessage()
            );

        } finally {
            executor.shutdown();
        }
    }

    // C: Search suitable teams for pending incidents concurrently
    public void searchTeamsConcurrently(
            List<RescueIncident> pendingIncidents,
            List<RescueTeam> teams) {

        if (pendingIncidents == null || pendingIncidents.isEmpty()) {
            System.out.println("No pending incidents to search.");
            return;
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(
                        getThreadCount(pendingIncidents.size())
                );

        try {
            List<Future<?>> futures = new ArrayList<>();

            for (RescueIncident incident : pendingIncidents) {

                futures.add(executor.submit(() -> {

                    List<RescueTeam> suitableTeams =
                            teamMatcher.findSuitableTeams(incident, teams);

                    System.out.println(
                            "[TEAM SEARCH] Incident: "
                                    + incident.getIncidentId()
                                    + " | Suitable teams: "
                                    + suitableTeams.size()
                                    + " | Thread: "
                                    + Thread.currentThread().getName()
                    );

                    for (RescueTeam team : suitableTeams) {
                        System.out.println(
                                "    - " + team.getTeamName()
                        );
                    }
                }));
            }

            for (Future<?> future : futures) {
                future.get();
            }

            System.out.println(
                    "All pending incidents searched successfully."
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Team searching was interrupted.");

        } catch (ExecutionException e) {
            System.out.println(
                    "Team search error: " + e.getCause().getMessage()
            );

        } finally {
            executor.shutdown();
        }
    }

    // Run both concurrent operations
    public void processAllConcurrently(IncidentManager manager) {

        System.out.println("\n===== CONCURRENT PROCESSING =====");

        List<RescueIncident> allIncidents =
                manager.getAllIncidents();

        List<RescueIncident> pendingIncidents =
                manager.getPendingIncidents();

        List<RescueTeam> teams =
                manager.getAllTeams();

        System.out.println("\n--- PARALLEL PRIORITY CALCULATION ---");

        calculatePrioritiesConcurrently(allIncidents);

        System.out.println("\n--- PARALLEL TEAM SEARCH ---");

        searchTeamsConcurrently(pendingIncidents, teams);

        System.out.println("\nConcurrent processing completed.");
    }
}
