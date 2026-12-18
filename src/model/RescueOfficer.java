
package model;

import exception.*;
import file.*;
import main.MainMenu;
import service.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


public class RescueOfficer extends Person {


    private String position;


    public RescueOfficer(String personId, String name,
                         String contactNumber, String email,
                         String position) {

        super(personId, name, contactNumber, email);
        this.position = position;
    }


    public String getPosition() {
        return position;
    }


    public void setPosition(String position) {
        this.position = position;
    }


    @Override
    public String getRole() {
        return "Rescue Officer";
    }

    @Override
    public void showMenu(MainMenu app) {
        this.app = app;
        boolean running = true;
        while (running) {
            System.out.println("\n===== RESCUE OFFICER MENU =====");
            System.out.println("1. View My Assigned Incidents");
            System.out.println("2. Report Rescue Incident");
            System.out.println("3. Logout");
            int choice = app.readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> viewAssignedIncidents();
                    case 2 -> reportIncident();
                    case 3 -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    public void viewAssignedIncidents() {

        System.out.println("\n--- MY ASSIGNED INCIDENTS ---");

        boolean found = false;

        for (RescueTeam team : app.manager.getAllTeams()) {

            for (RescueOfficer member : team.getMembers()) {

                if (member.getPersonId().equalsIgnoreCase(
                        this.getPersonId())) {

                    for (RescueIncident incident :
                            team.getAssignedIncidents()) {

                        found = true;

                        System.out.println("--------------------------");

                        System.out.println(
                                "Team: " + team.getTeamName()
                        );

                        System.out.println(
                                "Incident ID: " + incident.getIncidentId()
                        );

                        System.out.println(
                                "Location: " + incident.getLocation()
                        );

                        System.out.println(
                                "Priority: " + incident.getPriority()
                        );

                        System.out.println(
                                "Status: " + incident.getStatus()
                        );
                    }
                }
            }
        }

        if (!found) {
            System.out.println(
                    "No incidents currently assigned to you."
            );
        }
    }

}
