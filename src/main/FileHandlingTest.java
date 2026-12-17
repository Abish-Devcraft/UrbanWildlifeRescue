
package main;

import file.IncidentReportGenerator;
import file.IncidentFileManager;
import file.TeamFileManager;
import model.*;
import service.IncidentManager;
import model.TeamStatus;

import java.nio.file.Path;
import java.util.Arrays;

public class FileHandlingTest {

    public static void main(String[] args) throws Exception {

        IncidentManager manager = new IncidentManager();

        // Create a rescue officer
        RescueOfficer officer = new RescueOfficer(
                "OFF100",
                "David",
                "0771111111",
                "david@example.com",
                "Rescue Officer"
        );

        // Create equipment
        Equipment equipment = new Equipment(
                "EQ100",
                "Bird Rescue Net",
                "Rescue Equipment",
                "Good",
                true
        );

        // Create a rescue team
        RescueTeam team = new RescueTeam(
                "TEAM100",
                "Bird Rescue Team",
                Arrays.asList(officer),
                Arrays.asList("Bird"),
                Arrays.asList("Animal Handling"),
                Arrays.asList(equipment),
                TeamStatus.AVAILABLE,
                3
        );

        manager.addTeam(team);

        // Create an animal
        Animal animal = new Animal(
                "AN100",
                "Bird",
                "Injured",
                "Animal Handling"
        );

        // Create reporter
        Reporter reporter = new Reporter(
                "REP100",
                "Sarah",
                "0772222222",
                "sarah@example.com",
                "Public"
        );

        // Create an incident
        RescueIncident incident = new RescueIncident(
                "INC100",
                animal,
                2,
                "Negombo",
                true,
                "Medium",
                reporter
        );

        manager.addIncident(incident);

        // Save team information
        TeamFileManager teamFileManager =
                new TeamFileManager();

        teamFileManager.saveTeams(
                manager.getAllTeams(),
                Path.of("data/teams.csv")
        );

        // Save incident information
        IncidentFileManager incidentFileManager =
                new IncidentFileManager();

        incidentFileManager.saveIncidents(
                manager.getAllIncidents(),
                Path.of("data/incidents.csv")
        );

        // Generate reports
        IncidentReportGenerator reportGenerator =
                new IncidentReportGenerator();

        reportGenerator.generatePendingReport(
                manager.getAllIncidents(),
                Path.of("reports/pending_incidents.csv")
        );

        reportGenerator.generateCompletedReport(
                manager.getAllIncidents(),
                Path.of("reports/completed_incidents.csv")
        );

        System.out.println("CSV file handling test completed.");
        System.out.println("Teams saved successfully.");
        System.out.println("Incidents saved successfully.");
        System.out.println("Reports generated successfully.");



// Load saved rescue teams
        TeamFileManager teamLoader = new TeamFileManager();

        var loadedTeams = teamLoader.loadTeams(
                Path.of("data/teams.csv")
        );

// Load saved incidents using the loaded teams
        IncidentFileManager incidentLoader =
                new IncidentFileManager();

        var loadedIncidents = incidentLoader.loadIncidents(
                Path.of("data/incidents.csv"),
                loadedTeams
        );

// Display loaded information
        System.out.println("\n===== LOADED DATA =====");

        System.out.println("Teams loaded: " + loadedTeams.size());

        System.out.println("Incidents loaded: " + loadedIncidents.size());

        if (!loadedTeams.isEmpty()) {

            RescueTeam loadedTeam = loadedTeams.get(0);

            System.out.println("Team name: " + loadedTeam.getTeamName());

            System.out.println("Team members: "
                    + loadedTeam.getMembers().size());

            System.out.println("Team equipment: "
                    + loadedTeam.getEquipment().size());
        }

        if (!loadedIncidents.isEmpty()) {

            RescueIncident loadedIncident = loadedIncidents.get(0);

            System.out.println("Incident ID: "
                    + loadedIncident.getIncidentId());

            System.out.println("Animal: "
                    + loadedIncident.getAnimal().getAnimalCategory());

            System.out.println("Location: "
                    + loadedIncident.getLocation());

            System.out.println("Priority: "
                    + loadedIncident.getPriority());
        }

    }
}
