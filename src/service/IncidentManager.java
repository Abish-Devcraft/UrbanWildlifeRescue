package service;

import exception.IncidentNotFoundException;
import exception.InvalidIncidentException;
import exception.InvalidTeamException;
import model.IncidentStatus;
import model.RescueIncident;
import model.RescueTeam;
import model.TeamStatus;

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
        if (incident == null) {
            throw new InvalidIncidentException("Incident cannot be null.");
        }

        for (RescueIncident existing : incidents) {
            if (existing.getIncidentId().equalsIgnoreCase(
                    incident.getIncidentId())) {
                throw new InvalidIncidentException(
                        "An incident with this ID already exists.");
            }
        }

        priorityCalculator.updateIncidentPriority(incident);
        incidents.add(incident);
    }

    public void addTeam(RescueTeam team) {
        if (team == null) {
            throw new InvalidTeamException("Team cannot be null.");
        }

        for (RescueTeam existing : teams) {
            if (existing.getTeamId().equalsIgnoreCase(team.getTeamId())) {
                throw new InvalidTeamException(
                        "A team with this ID already exists.");
            }
        }

        teams.add(team);
    }

    public List<RescueIncident> getAllIncidents() {
        return new ArrayList<>(incidents);
    }

    public List<RescueTeam> getAllTeams() {
        return new ArrayList<>(teams);
    }

    public RescueIncident getIncidentById(String incidentId) {
        if (incidentId == null || incidentId.isBlank()) {
            throw new InvalidIncidentException(
                    "Incident ID cannot be empty.");
        }

        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equalsIgnoreCase(
                    incidentId.trim())) {
                return incident;
            }
        }

        throw new IncidentNotFoundException(
                "Incident not found: " + incidentId);
    }

    public List<RescueTeam> findTeamsForIncident(
            RescueIncident incident) {

        if (incident == null) {
            throw new InvalidIncidentException("Incident cannot be null.");
        }

        return teamMatcher.findSuitableTeams(incident, teams);
    }

    public boolean assignTeam(RescueIncident incident, RescueTeam team) {
        if (incident == null) {
            throw new InvalidIncidentException("Incident cannot be null.");
        }

        if (team == null) {
            throw new InvalidTeamException("Team cannot be null.");
        }

        if (!incidents.contains(incident)) {
            throw new IncidentNotFoundException(
                    "Incident is not registered with this manager.");
        }

        if (!teams.contains(team)) {
            throw new InvalidTeamException(
                    "Team is not registered with this manager.");
        }

        if (incident.getAssignedTeam() != null) {
            return false;
        }

        if (team.getStatus() == TeamStatus.UNAVAILABLE
                || team.getCurrentWorkload()
                >= team.getMaxSimultaneousIncidents()) {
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
            RescueIncident incident, IncidentStatus status) {

        if (incident == null) {
            throw new InvalidIncidentException("Incident cannot be null.");
        }

        if (status == null) {
            throw new InvalidIncidentException("Status cannot be null.");
        }

        if (!incidents.contains(incident)) {
            throw new IncidentNotFoundException(
                    "Incident is not registered with this manager.");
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

    public void updateIncidentStatus(
            String incidentId, IncidentStatus status) {

        RescueIncident incident = getIncidentById(incidentId);
        updateIncidentStatus(incident, status);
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