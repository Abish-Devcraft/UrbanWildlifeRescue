
package main;

import model.*;
import service.IncidentManager;
import model.IncidentStatus;
import model.TeamStatus;
import java.util.Arrays;

public class IncidentManagerTest {

    public static void main(String[] args) {

        // Create a rescue officer
        RescueOfficer officer = new RescueOfficer(
                "OFF002",
                "Michael",
                "0773333333",
                "michael@example.com",
                "Rescue Officer"
        );

        // Create equipment
        Equipment equipment = new Equipment(
                "EQ002",
                "Animal Rescue Kit",
                "Rescue Equipment",
                "Good",
                true
        );

        // Create rescue team
        RescueTeam team = new RescueTeam(
                "TEAM002",
                "Wildlife Rescue Team",
                Arrays.asList(officer),
                Arrays.asList("Bird"),
                Arrays.asList("Animal Handling"),
                Arrays.asList(equipment),
                TeamStatus.AVAILABLE,
                3
        );

        // Create animal
        Animal animal = new Animal(
                "A003",
                "Bird",
                "Injured",
                "Animal Handling"
        );

        // Create reporter
        Reporter reporter = new Reporter(
                "R003",
                "Emma",
                "0774444444",
                "emma@example.com",
                "Public"
        );

        // Create incident
        RescueIncident incident = new RescueIncident(
                "INC003",
                animal,
                2,
                "Negombo",
                true,
                "Medium",
                reporter
        );

        // Create incident manager
        IncidentManager manager = new IncidentManager();

        // Register team and incident
        manager.addTeam(team);
        manager.addIncident(incident);

        // Find suitable teams
        System.out.println("Suitable teams: "
                + manager.findTeamsForIncident(incident).size());

        // Assign team
        boolean assigned = manager.assignTeam(incident, team);
        boolean secondAssignment = manager.assignTeam(incident, team);
        System.out.println("Second assignment successful: " + secondAssignment);

        System.out.println("Assignment successful: " + assigned);
        System.out.println("Incident status: " + incident.getStatus());
        System.out.println("Team status: " + team.getStatus());
        System.out.println("Team workload: " + team.getCurrentWorkload());

        // Complete the incident
        manager.updateIncidentStatus(incident, IncidentStatus.COMPLETED);

        System.out.println("Updated incident status: " + incident.getStatus());
        System.out.println("Updated team workload: " + team.getCurrentWorkload());
        System.out.println("Updated team status: " + team.getStatus());
    }
}
