
package file;

import model.IncidentStatus;
import model.RescueIncident;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class IncidentReportGenerator {

    private final IncidentFileManager incidentFileManager;

    public IncidentReportGenerator() {
        incidentFileManager = new IncidentFileManager();
    }

    public void generateAllIncidentsReport(
            List<RescueIncident> incidents,
            Path filePath) throws IOException {

        incidentFileManager.saveIncidents(
                incidents,
                filePath
        );
    }

    public void generatePendingReport(
            List<RescueIncident> incidents,
            Path filePath) throws IOException {

        List<RescueIncident> pendingIncidents =
                new ArrayList<>();

        for (RescueIncident incident : incidents) {

            if (incident.getStatus()
                    == IncidentStatus.PENDING_ASSIGNMENT
                    || incident.getStatus()
                    == IncidentStatus.REPORTED) {

                pendingIncidents.add(incident);
            }
        }

        incidentFileManager.saveIncidents(
                pendingIncidents,
                filePath
        );
    }

    public void generateCompletedReport(
            List<RescueIncident> incidents,
            Path filePath) throws IOException {

        List<RescueIncident> completedIncidents =
                new ArrayList<>();

        for (RescueIncident incident : incidents) {

            if (incident.getStatus()
                    == IncidentStatus.COMPLETED) {

                completedIncidents.add(incident);
            }
        }

        incidentFileManager.saveIncidents(
                completedIncidents,
                filePath
        );
    }
}
