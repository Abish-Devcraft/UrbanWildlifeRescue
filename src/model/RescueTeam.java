
package model;

import java.util.ArrayList;
import java.util.List;

public class RescueTeam {


    private String teamId;
    private String teamName;

    private List<RescueOfficer> members;
    private List<String> supportedCategories;
    private List<String> skills;
    private List<Equipment> equipment;

    private String status;
    private int maxSimultaneousIncidents;
    private List<RescueIncident> assignedIncidents;

    // Constructor
    public RescueTeam(String teamId, String teamName,
                      List<RescueOfficer> members,
                      List<String> supportedCategories,
                      List<String> skills,
                      List<Equipment> equipment,
                      String status,
                      int maxSimultaneousIncidents) {

        this.teamId = teamId;
        this.teamName = teamName;

        this.members = new ArrayList<>(members);
        this.supportedCategories = new ArrayList<>(supportedCategories);
        this.skills = new ArrayList<>(skills);
        this.equipment = new ArrayList<>(equipment);

        this.status = status;
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
        this.assignedIncidents = new ArrayList<>();
    }

    // Getters
    public String getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public List<RescueOfficer> getMembers() {
        return new ArrayList<>(members);
    }

    public List<String> getSupportedCategories() {
        return new ArrayList<>(supportedCategories);
    }

    public List<String> getSkills() {
        return new ArrayList<>(skills);
    }

    public List<Equipment> getEquipment() {
        return new ArrayList<>(equipment);
    }

    public String getStatus() {
        return status;
    }

    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }

    public List<RescueIncident> getAssignedIncidents() {
        return new ArrayList<>(assignedIncidents);
    }

    // Setters
    public void setStatus(String status) {
        this.status = status;
    }

    public void setMaxSimultaneousIncidents(int maximum) {
        this.maxSimultaneousIncidents = maximum;
    }

    // Relationship management methods
    public void addMember(RescueOfficer officer) {
        members.add(officer);
    }

    public void addEquipment(Equipment item) {
        equipment.add(item);
    }

    public void addAssignedIncident(RescueIncident incident) {
        assignedIncidents.add(incident);
    }

    public void removeAssignedIncident(RescueIncident incident) {
        assignedIncidents.remove(incident);
    }

    public int getCurrentWorkload() {
        return assignedIncidents.size();
    }
}
