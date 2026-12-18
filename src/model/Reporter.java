
package model;

import exception.*;
import file.*;
import main.MainMenu;
import service.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


public class Reporter extends Person {


    private String reporterType;


    public Reporter(String personId, String name,
                    String contactNumber, String email,
                    String reporterType) {

        super(personId, name, contactNumber, email);
        this.reporterType = reporterType;
    }


    public String getReporterType() {
        return reporterType;
    }


    public void setReporterType(String reporterType) {
        this.reporterType = reporterType;
    }


    @Override
    public String getRole() {
        return "Reporter";
    }

    @Override
    public void showMenu(MainMenu app) {
        this.app = app;
        boolean running = true;
        while (running) {
            System.out.println("\n===== REPORTER MENU =====");
            System.out.println("1. Register Rescue Incident");
            System.out.println("2. View My Incidents");
            System.out.println("3. Logout");
            int choice = app.readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> reportIncident();
                    case 2 -> viewMyIncidents();
                    case 3 -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    public void viewMyIncidents() {

        System.out.println("\n--- MY INCIDENTS ---");

        boolean found = false;

        for (RescueIncident incident : app.manager.getAllIncidents()) {

            Person reportedBy = incident.getReportedBy();

            if (reportedBy != null
                    && reportedBy.getPersonId().equalsIgnoreCase(
                    this.getPersonId())) {

                found = true;

                System.out.println("--------------------------");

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

        if (!found) {
            System.out.println(
                    "You have not registered any incidents."
            );
        }
    }

}
