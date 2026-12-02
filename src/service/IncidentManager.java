
package service;

import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;
import java.util.List;

public class IncidentManager {

    private List<RescueIncident> incidents;
    private List<RescueTeam> teams;

    private PriorityCalculator priorityCalculator;
    private TeamMatcher teamMatcher;

    public IncidentManager() {

        incidents = new ArrayList<>();
        teams = new ArrayList<>();

        priorityCalculator = new PriorityCalculator();
        teamMatcher = new TeamMatcher();
    }


    public void addIncident(RescueIncident incident) {

        incidents.add(incident);

        priorityCalculator.updateIncidentPriority(incident);
    }


    public void addTeam(RescueTeam team) {

        teams.add(team);
    }


    public List<RescueIncident> getAllIncidents() {

        return new ArrayList<>(incidents);
    }


    public List<RescueTeam> getAllTeams() {

        return new ArrayList<>(teams);
    }


    public List<RescueTeam> findTeamsForIncident(
            RescueIncident incident) {

        return teamMatcher.findSuitableTeams(
                incident, teams);
    }



    public boolean assignTeam(
            RescueIncident incident,
            RescueTeam team) {

        if (incident == null || team == null) {
            return false;
        }

        if (!incidents.contains(incident)) {
            return false;
        }

        // Prevent duplicate assignment
        if (incident.getAssignedTeam() != null) {
            return false;
        }

        if (!teamMatcher.isSuitable(team, incident)) {
            return false;
        }

        team.addAssignedIncident(incident);

        incident.setAssignedTeam(team);
        incident.setStatus("Assigned");
        team.setStatus("Assigned");

        return true;
    }


    public void updateIncidentStatus(
            RescueIncident incident, String status) {

        if (incident == null || status == null || status.isBlank()) {
            return;
        }

        incident.setStatus(status);


        if (status.equalsIgnoreCase("Completed")) {

            RescueTeam assignedTeam = incident.getAssignedTeam();

            if (assignedTeam != null) {

                assignedTeam.removeAssignedIncident(incident);


                if (assignedTeam.getCurrentWorkload() == 0) {
                    assignedTeam.setStatus("Available");
                } else {
                    assignedTeam.setStatus("Assigned");
                }
            }
        }
    }
    public List<RescueIncident> getPendingIncidents() {

        List<RescueIncident> pending = new ArrayList<>();

        for (RescueIncident incident : incidents) {

            if (incident.getStatus()
                    .equalsIgnoreCase("Pending Assignment")) {

                pending.add(incident);
            }
        }

        return pending;
    }
}
