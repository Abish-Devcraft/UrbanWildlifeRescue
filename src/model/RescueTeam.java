package model;

import exception.InvalidTeamException;
import java.util.ArrayList;
import java.util.List;

public class RescueTeam {

    private String teamId;
    private String teamName;

    private List<RescueOfficer> members;
    private List<String> supportedCategories;
    private List<String> skills;
    private List<Equipment> equipment;

    private TeamStatus status;
    private int maxSimultaneousIncidents;
    private List<RescueIncident> assignedIncidents;

    public RescueTeam(String teamId, String teamName,
                      List<RescueOfficer> members,
                      List<String> supportedCategories,
                      List<String> skills,
                      List<Equipment> equipment,
                      TeamStatus status,
                      int maxSimultaneousIncidents) {

        if (teamId == null || teamId.isBlank()) {
            throw new InvalidTeamException("Team ID cannot be empty.");
        }
        if (teamName == null || teamName.isBlank()) {
            throw new InvalidTeamException("Team name cannot be empty.");
        }
        if (members == null || supportedCategories == null
                || skills == null || equipment == null) {
            throw new InvalidTeamException("Team lists cannot be null.");
        }
        if (status == null) {
            throw new InvalidTeamException("Team status cannot be null.");
        }
        if (maxSimultaneousIncidents < 1) {
            throw new InvalidTeamException(
                    "Maximum simultaneous incidents must be at least 1.");
        }

        for (RescueOfficer officer : members) {
            if (officer == null) {
                throw new InvalidTeamException(
                        "Team cannot contain a null officer.");
            }
        }

        for (Equipment item : equipment) {
            if (item == null) {
                throw new InvalidTeamException(
                        "Team cannot contain null equipment.");
            }
        }

        this.teamId = teamId.trim();
        this.teamName = teamName.trim();
        this.members = new ArrayList<>(members);
        this.supportedCategories = new ArrayList<>(supportedCategories);
        this.skills = new ArrayList<>(skills);
        this.equipment = new ArrayList<>(equipment);
        this.status = status;
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
        this.assignedIncidents = new ArrayList<>();
    }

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

    public TeamStatus getStatus() {
        return status;
    }

    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }

    public List<RescueIncident> getAssignedIncidents() {
        return new ArrayList<>(assignedIncidents);
    }

    public void setStatus(TeamStatus status) {
        if (status == null) {
            throw new InvalidTeamException("Team status cannot be null.");
        }
        this.status = status;
    }

    public void setMaxSimultaneousIncidents(int maximum) {
        if (maximum < 1) {
            throw new InvalidTeamException(
                    "Maximum simultaneous incidents must be at least 1.");
        }
        if (maximum < assignedIncidents.size()) {
            throw new InvalidTeamException(
                    "Maximum cannot be less than the current workload.");
        }
        this.maxSimultaneousIncidents = maximum;
    }

    public void addMember(RescueOfficer officer) {
        if (officer == null) {
            throw new InvalidTeamException("Officer cannot be null.");
        }

        for (RescueOfficer member : members) {
            if (member.getPersonId().equals(officer.getPersonId())) {
                throw new InvalidTeamException(
                        "This officer is already a member of the team.");
            }
        }

        members.add(officer);
    }

    public void addEquipment(Equipment item) {
        if (item == null) {
            throw new InvalidTeamException("Equipment cannot be null.");
        }

        for (Equipment existing : equipment) {
            if (existing.getEquipmentId().equals(item.getEquipmentId())) {
                throw new InvalidTeamException(
                        "This equipment is already assigned to the team.");
            }
        }

        equipment.add(item);
    }

    public void addAssignedIncident(RescueIncident incident) {
        if (incident == null) {
            throw new InvalidTeamException("Incident cannot be null.");
        }

        if (assignedIncidents.contains(incident)) {
            throw new InvalidTeamException(
                    "This incident is already assigned to the team.");
        }

        if (assignedIncidents.size() >= maxSimultaneousIncidents) {
            throw new InvalidTeamException(
                    "Team has reached its maximum incident capacity.");
        }

        assignedIncidents.add(incident);
    }

    public void removeAssignedIncident(RescueIncident incident) {
        if (incident != null) {
            assignedIncidents.remove(incident);
        }
    }

    public int getCurrentWorkload() {
        return assignedIncidents.size();
    }
}