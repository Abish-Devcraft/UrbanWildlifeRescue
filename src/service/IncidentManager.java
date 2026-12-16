
package service;

import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;
import java.util.List;
import model.IncidentStatus;
import model.TeamStatus;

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
        incident.setStatus(IncidentStatus.ASSIGNED);
        team.setStatus(TeamStatus.ASSIGNED);

        return true;
    }


    public void updateIncidentStatus(
            RescueIncident incident,
            IncidentStatus status) {

        if (incident == null || status == null) {
            return;
        }

        incident.setStatus(status);

        if (status == IncidentStatus.COMPLETED
                || status == IncidentStatus.CANCELLED) {

            RescueTeam assignedTeam = incident.getAssignedTeam();

            if (assignedTeam != null) {

                assignedTeam.removeAssignedIncident(incident);

                if (assignedTeam.getCurrentWorkload() == 0) {
                    assignedTeam.setStatus(TeamStatus.AVAILABLE);
                } else {
                    assignedTeam.setStatus(TeamStatus.ASSIGNED);
                }

                incident.setAssignedTeam(null);
            }
        }
    }
    public List<RescueIncident> getPendingIncidents() {

        List<RescueIncident> pending = new ArrayList<>();

        for (RescueIncident incident : incidents) {

            if (incident.getStatus()
                    == IncidentStatus.PENDING_ASSIGNMENT) {
                pending.add(incident);
            }
        }

        return pending;
    }
}
