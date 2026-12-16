
package model;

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
    private Reporter reporter;
    private LocalDateTime reportedAt;


    public RescueIncident(String incidentId, Animal animal,
                          int numberOfAnimals, String location,
                          boolean immediateDanger,
                          String environmentalRisk,
                          Reporter reporter) {

        this.incidentId = incidentId;
        this.animal = animal;
        this.numberOfAnimals = numberOfAnimals;
        this.location = location;
        this.immediateDanger = immediateDanger;
        this.environmentalRisk = environmentalRisk;
        this.reporter = reporter;

        this.priority = PriorityLevel.NOT_ASSESSED;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;
        this.reportedAt = LocalDateTime.now();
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

    public Reporter getReporter() {
        return reporter;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }


    public void setPriority(PriorityLevel priority) {
        this.priority = priority;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setImmediateDanger(boolean immediateDanger) {
        this.immediateDanger = immediateDanger;
    }

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public void setAssignedTeam(RescueTeam assignedTeam) {
        this.assignedTeam = assignedTeam;
    }

    public void setReportedAt(LocalDateTime reportedAt) {
        this.reportedAt = reportedAt;
    }
}
