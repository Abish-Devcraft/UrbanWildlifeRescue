
package file;

import model.RescueIncident;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class IncidentReportGenerator {

    private IncidentFileManager incidentFileManager;

    // Constructor
    public IncidentReportGenerator() {
        incidentFileManager = new IncidentFileManager();
    }

    // Generate a report containing all incidents
    public void generateAllIncidentsReport(
            List<RescueIncident> incidents,
            Path filePath) throws IOException {

        incidentFileManager.saveIncidents(
                incidents,
                filePath
        );
    }

    // Generate a report containing pending incidents
    public void generatePendingReport(
            List<RescueIncident> incidents,
            Path filePath) throws IOException {

        List<RescueIncident> pendingIncidents =
                new ArrayList<>();

        for (RescueIncident incident : incidents) {

            if (incident.getStatus().equalsIgnoreCase(
                    "Pending Assignment")) {

                pendingIncidents.add(incident);
            }
        }

        incidentFileManager.saveIncidents(
                pendingIncidents,
                filePath
        );
    }

    // Generate a report containing completed incidents
    public void generateCompletedReport(
            List<RescueIncident> incidents,
            Path filePath) throws IOException {

        List<RescueIncident> completedIncidents =
                new ArrayList<>();

        for (RescueIncident incident : incidents) {

            if (incident.getStatus().equalsIgnoreCase(
                    "Completed")) {

                completedIncidents.add(incident);
            }
        }

        incidentFileManager.saveIncidents(
                completedIncidents,
                filePath
        );
    }
}
