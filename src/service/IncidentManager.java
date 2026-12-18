package service;

import exception.IncidentNotFoundException;
import exception.InvalidIncidentException;
import exception.InvalidTeamException;
import model.IncidentStatus;
import model.RescueIncident;
import model.RescueTeam;
import model.TeamStatus;

import exception.TeamUnavailableException;
import exception.MissingEquipmentException;

import java.util.ArrayList;
import java.util.List;

import service.SystemLogger;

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


    public synchronized void addIncident(RescueIncident incident) {
        validateIncident(incident);

        priorityCalculator.updateIncidentPriority(incident);
        incidents.add(incident);

        SystemLogger.info(
                "New incident created: " + incident.getIncidentId()
        );
    }

    public synchronized void loadIncident(RescueIncident incident) {
        validateIncident(incident);

        priorityCalculator.updateIncidentPriority(incident);
        incidents.add(incident);
    }

    private void validateIncident(RescueIncident incident) {
        if (incident == null) {
            throw new InvalidIncidentException(
                    "Incident cannot be null."
            );
        }

        for (RescueIncident existing : incidents) {
            if (existing.getIncidentId().equalsIgnoreCase(
                    incident.getIncidentId())) {

                throw new InvalidIncidentException(
                        "An incident with this ID already exists."
                );
            }
        }
    }


    public synchronized void addTeam(RescueTeam team) {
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

    public synchronized List<RescueIncident> getAllIncidents() {
        return new ArrayList<>(incidents);
    }

    public synchronized List<RescueTeam> getAllTeams() {
        return new ArrayList<>(teams);
    }

    public  synchronized RescueIncident getIncidentById(String incidentId) {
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

    public synchronized List<RescueTeam> findTeamsForIncident(
            RescueIncident incident) {

        if (incident == null) {
            throw new InvalidIncidentException("Incident cannot be null.");
        }

        return teamMatcher.findSuitableTeams(incident, teams);
    }


    public synchronized boolean assignTeam(
            RescueIncident incident, RescueTeam team) {

        if (incident == null) {
            throw new InvalidIncidentException(
                    "Incident cannot be null.");
        }

        if (team == null) {
            throw new InvalidTeamException(
                    "Team cannot be null.");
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

        if (team.getStatus() == TeamStatus.UNAVAILABLE) {
            throw new TeamUnavailableException(
                    "Team " + team.getTeamName() + " is unavailable."
            );
        }

        if (team.getCurrentWorkload()
                >= team.getMaxSimultaneousIncidents()) {

            throw new TeamUnavailableException(
                    "Team " + team.getTeamName()
                            + " has reached its maximum incident capacity."
            );
        }


        if (incident.getAnimal() == null) {
            return false;
        }

        String category =
                incident.getAnimal().getAnimalCategory();

        boolean categorySupported = false;

        for (String supported : team.getSupportedCategories()) {
            if (supported != null && category != null
                    && supported.equalsIgnoreCase(category.trim())) {
                categorySupported = true;
                break;
            }
        }

        if (!categorySupported) {
            return false;
        }


        if (!teamMatcher.isSuitable(team, incident)) {
            throw new MissingEquipmentException(
                    "Team " + team.getTeamName()
                            + " does not have the required skill or available equipment.");
        }


        team.addAssignedIncident(incident);
        incident.setAssignedTeam(team);
        incident.setStatus(IncidentStatus.ASSIGNED);
        team.setStatus(TeamStatus.ASSIGNED);
        SystemLogger.info(
                "Team " + team.getTeamName()
                        + " assigned to incident "
                        + incident.getIncidentId()
        );

        return true;
    }


    public synchronized void updateIncidentStatus(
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
                SystemLogger.info(
                        "Incident status updated: "
                                + incident.getIncidentId()
                                + " -> " + status
                );
            }
        }
    }

    public synchronized void updateIncidentStatus(
            String incidentId, IncidentStatus status) {

        RescueIncident incident = getIncidentById(incidentId);
        updateIncidentStatus(incident, status);
    }

    public synchronized List<RescueIncident> getPendingIncidents() {
        List<RescueIncident> pending = new ArrayList<>();

        for (RescueIncident incident : incidents) {
            if (incident.getStatus()
                    == IncidentStatus.PENDING_ASSIGNMENT) {
                pending.add(incident);
            }
        }

        return pending;
    }

    public synchronized String generateIncidentId() {
        int max = 0;
        for (RescueIncident i : incidents) {
            String digits = i.getIncidentId().replaceAll("\\D", "");
            if (!digits.isEmpty() && digits.length() <= 6) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }

        String id;
        boolean exists;
        do {
            max++;
            id = String.format("INC-%04d", max);
            exists = false;
            for (RescueIncident i : incidents) {
                if (i.getIncidentId().equalsIgnoreCase(id)) {
                    exists = true;
                    break;
                }
            }
        } while (exists);

        return id;
    }
}