
package model;

import exception.InvalidIncidentException;
import java.time.LocalDateTime;

public class RescueIncident {

    private String incidentId;
    private Animal animal;
    private int numberOfAnimals;
    private String location;
    private boolean immediateDanger;
    private String environmentalRisk;
    private RescueTeam assignedTeam;
    private PriorityLevel priority;
    private IncidentStatus status;
    private Person reportedBy;
    private LocalDateTime reportedAt;

    // Existing constructor retained for compatibility.
    public RescueIncident(
            String incidentId,
            Animal animal,
            int numberOfAnimals,
            String location,
            boolean immediateDanger,
            String environmentalRisk,
            Reporter reporter) {

        this(
                incidentId,
                animal,
                numberOfAnimals,
                location,
                immediateDanger,
                environmentalRisk,
                (Person) reporter
        );
    }

    // New constructor: supports all three user roles.
    public RescueIncident(
            String incidentId,
            Animal animal,
            int numberOfAnimals,
            String location,
            boolean immediateDanger,
            String environmentalRisk,
            Person reportedBy) {

        validateIncident(
                incidentId,
                animal,
                numberOfAnimals,
                location,
                environmentalRisk,
                reportedBy
        );

        this.incidentId = incidentId.trim();
        this.animal = animal;
        this.numberOfAnimals = numberOfAnimals;
        this.location = location.trim();
        this.immediateDanger = immediateDanger;
        this.environmentalRisk = environmentalRisk.trim();
        this.reportedBy = reportedBy;

        this.priority = PriorityLevel.NOT_ASSESSED;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;
        this.reportedAt = LocalDateTime.now();
    }

    private void validateIncident(
            String incidentId,
            Animal animal,
            int numberOfAnimals,
            String location,
            String environmentalRisk,
            Person reportedBy) {

        if (incidentId == null || incidentId.isBlank()) {
            throw new InvalidIncidentException(
                    "Incident ID cannot be empty.");
        }

        if (animal == null) {
            throw new InvalidIncidentException(
                    "An incident must have an animal.");
        }

        if (numberOfAnimals < 1) {
            throw new InvalidIncidentException(
                    "Number of animals must be at least 1.");
        }

        if (location == null || location.isBlank()) {
            throw new InvalidIncidentException(
                    "Incident location cannot be empty.");
        }

        if (environmentalRisk == null
                || environmentalRisk.isBlank()) {
            throw new InvalidIncidentException(
                    "Environmental risk cannot be empty.");
        }

        if (reportedBy == null) {
            throw new InvalidIncidentException(
                    "An incident must have a reporting person.");
        }
    }

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public int getNumberOfAnimals() {
        return numberOfAnimals;
    }

    public String getLocation() {
        return location;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public String getEnvironmentalRisk() {
        return environmentalRisk;
    }

    public PriorityLevel getPriority() {
        return priority;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    // Backward compatibility for existing Reporter-based code.
    public Reporter getReporter() {
        if (reportedBy instanceof Reporter reporter) {
            return reporter;
        }

        return null;
    }

    // Returns the actual reporting person for every role.
    public Person getReportedBy() {
        return reportedBy;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public void setPriority(PriorityLevel priority) {
        if (priority == null) {
            throw new InvalidIncidentException(
                    "Priority cannot be null.");
        }

        this.priority = priority;
    }

    public void setStatus(IncidentStatus status) {
        if (status == null) {
            throw new InvalidIncidentException(
                    "Incident status cannot be null.");
        }

        this.status = status;
    }

    public void setLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new InvalidIncidentException(
                    "Incident location cannot be empty.");
        }

        this.location = location.trim();
    }

    public void setImmediateDanger(boolean immediateDanger) {
        this.immediateDanger = immediateDanger;
    }

    public void setAssignedTeam(RescueTeam assignedTeam) {
        this.assignedTeam = assignedTeam;
    }

    public void setReportedAt(LocalDateTime reportedAt) {
        if (reportedAt == null) {
            throw new InvalidIncidentException(
                    "Reported date cannot be null.");
        }

        this.reportedAt = reportedAt;
    }
}
