
package file;

import model.Animal;
import model.Reporter;
import model.RescueIncident;
import model.RescueTeam;
import model.IncidentStatus;
import model.PriorityLevel;
import model.TeamStatus;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IncidentFileManager {

    private static final String[] HEADERS = {
            "incidentId",
            "animalId",
            "animalCategory",
            "condition",
            "specialRequirements",
            "numberOfAnimals",
            "location",
            "immediateDanger",
            "environmentalRisk",
            "priority",
            "status",
            "reporterId",
            "reporterName",
            "reporterContact",
            "reporterEmail",
            "reporterType",
            "reportedAt",
            "assignedTeamId"
    };

    public void saveIncidents(
            List<RescueIncident> incidents,
            Path filePath) throws IOException {

        List<String[]> rows = new ArrayList<>();
        rows.add(HEADERS);

        for (RescueIncident incident : incidents) {

            Animal animal = incident.getAnimal();
            Reporter reporter = incident.getReporter();

            RescueTeam assignedTeam = incident.getAssignedTeam();

            String assignedTeamId = "";

            if (assignedTeam != null) {
                assignedTeamId = assignedTeam.getTeamId();
            }

            String[] row = {
                    incident.getIncidentId(),
                    animal.getAnimalId(),
                    animal.getAnimalCategory(),
                    animal.getCondition(),
                    animal.getSpecialRequirements(),
                    String.valueOf(incident.getNumberOfAnimals()),
                    incident.getLocation(),
                    String.valueOf(incident.isImmediateDanger()),
                    incident.getEnvironmentalRisk(),
                    incident.getPriority().name(),
                    incident.getStatus().name(),
                    reporter.getPersonId(),
                    reporter.getName(),
                    reporter.getContactNumber(),
                    reporter.getEmail(),
                    reporter.getReporterType(),
                    incident.getReportedAt().toString(),
                    assignedTeamId
            };

            rows.add(row);
        }

        CsvUtil.writeCsv(filePath, rows);
    }

    public List<RescueIncident> loadIncidents(
            Path filePath,
            List<RescueTeam> teams) throws IOException {

        List<String[]> rows = CsvUtil.readCsv(filePath);

        List<RescueIncident> incidents = new ArrayList<>();

        Map<String, RescueTeam> teamMap = new HashMap<>();

        for (RescueTeam team : teams) {
            teamMap.put(team.getTeamId(), team);
        }

        for (int i = 1; i < rows.size(); i++) {

            String[] row = rows.get(i);

            if (row.length != HEADERS.length) {
                throw new IOException(
                        "Invalid CSV row at line " + (i + 1)
                                + ": expected " + HEADERS.length
                                + " columns but found " + row.length
                );
            }

            Animal animal = new Animal(
                    row[1],
                    row[2],
                    row[3],
                    row[4]
            );

            Reporter reporter = new Reporter(
                    row[11],
                    row[12],
                    row[13],
                    row[14],
                    row[15]
            );

            RescueIncident incident = new RescueIncident(
                    row[0],
                    animal,
                    Integer.parseInt(row[5]),
                    row[6],
                    Boolean.parseBoolean(row[7]),
                    row[8],
                    reporter
            );

            incident.setPriority(
                    PriorityLevel.fromString(row[9])
            );

            incident.setStatus(
                    IncidentStatus.fromString(row[10])
            );

            incident.setReportedAt(
                    LocalDateTime.parse(row[16])
            );

            String assignedTeamId = row[17];

            if (!assignedTeamId.isBlank()) {

                RescueTeam assignedTeam = teamMap.get(assignedTeamId);

                if (assignedTeam != null) {

                    incident.setAssignedTeam(assignedTeam);

                    assignedTeam.addAssignedIncident(incident);
                    assignedTeam.setStatus(TeamStatus.ASSIGNED);
                }
            }

            incidents.add(incident);
        }

        return incidents;
    }
}
