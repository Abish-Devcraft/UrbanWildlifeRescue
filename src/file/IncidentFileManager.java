
package file;

import model.Animal;
import model.Person;
import model.Reporter;
import model.RescueIncident;
import model.RescueTeam;
import model.IncidentStatus;
import model.PriorityLevel;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class IncidentFileManager {

    // Original format retained for backward compatibility.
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

    // Reference-based format.
    private static final String[] REFERENCE_HEADERS = {
            "incidentId",
            "animalId",
            "numberOfAnimals",
            "location",
            "immediateDanger",
            "environmentalRisk",
            "priority",
            "status",
            "reporterId",
            "reportedAt",
            "assignedTeamId"
    };

    /*
     * LEGACY SAVE METHOD
     * Retains the original CSV format.
     */
    public void saveIncidents(
            List<RescueIncident> incidents,
            Path filePath
    ) throws IOException {

        if (incidents == null) {
            throw new IllegalArgumentException(
                    "Incident list cannot be null."
            );
        }

        List<String[]> rows = new ArrayList<>();
        rows.add(HEADERS);

        for (RescueIncident incident : incidents) {

            if (incident == null) {
                throw new IllegalArgumentException(
                        "Incident cannot be null."
                );
            }

            Animal animal = incident.getAnimal();
            Person reportedBy = incident.getReportedBy();
            RescueTeam assignedTeam = incident.getAssignedTeam();

            if (reportedBy == null) {
                throw new IllegalArgumentException(
                        "Incident reporting person cannot be null."
                );
            }

            String assignedTeamId = "";

            if (assignedTeam != null) {
                assignedTeamId = assignedTeam.getTeamId();
            }

            String reporterType;

            if (reportedBy instanceof Reporter reporter) {
                reporterType = reporter.getReporterType();
            } else {
                reporterType = reportedBy.getClass().getSimpleName();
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
                    reportedBy.getPersonId(),
                    reportedBy.getName(),
                    reportedBy.getContactNumber(),
                    reportedBy.getEmail(),
                    reporterType,
                    incident.getReportedAt().toString(),
                    assignedTeamId
            };

            rows.add(row);
        }

        CsvUtil.writeCsv(filePath, rows);
    }

    /*
     * LEGACY LOAD METHOD
     * Reconstructs animal and reporter details from incidents.csv.
     */
    public List<RescueIncident> loadIncidents(
            Path filePath,
            List<RescueTeam> teams
    ) throws IOException {

        List<String[]> rows = CsvUtil.readCsv(filePath);
        List<RescueIncident> incidents = new ArrayList<>();

        if (rows.isEmpty()) {
            throw new IOException("Incident CSV is empty.");
        }

        if (!Arrays.equals(rows.get(0), HEADERS)) {
            throw new IOException("Invalid incident CSV headers.");
        }

        Map<String, RescueTeam> teamMap = new HashMap<>();

        for (RescueTeam team : teams) {
            teamMap.put(
                    team.getTeamId().toLowerCase(Locale.ROOT),
                    team
            );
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

            try {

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
                        parseBoolean(row[7]),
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

                    RescueTeam assignedTeam = teamMap.get(
                            assignedTeamId.toLowerCase(Locale.ROOT)
                    );

                    if (assignedTeam != null) {
                        incident.setAssignedTeam(assignedTeam);
                        assignedTeam.addAssignedIncident(incident);
                    }
                }

                incidents.add(incident);

            } catch (IllegalArgumentException e) {

                throw new IOException(
                        "Invalid incident data at row " + (i + 1)
                                + ": " + e.getMessage(),
                        e
                );
            }
        }

        return incidents;
    }

    /*
     * REFERENCE-BASED SAVE METHOD
     * Saves related IDs instead of duplicated details.
     */
    public void saveIncidentsWithReferences(
            List<RescueIncident> incidents,
            Path filePath
    ) throws IOException {

        if (incidents == null) {
            throw new IllegalArgumentException(
                    "Incident list cannot be null."
            );
        }

        List<String[]> rows = new ArrayList<>();
        rows.add(REFERENCE_HEADERS);

        Set<String> incidentIds = new HashSet<>();

        for (RescueIncident incident : incidents) {

            if (incident == null) {
                throw new IllegalArgumentException(
                        "Incident cannot be null."
                );
            }

            if (incident.getReportedBy() == null) {
                throw new IllegalArgumentException(
                        "Incident reporting person cannot be null."
                );
            }

            String incidentId = incident.getIncidentId();

            if (!incidentIds.add(
                    incidentId.toLowerCase(Locale.ROOT))) {

                throw new IllegalArgumentException(
                        "Duplicate incident ID: " + incidentId
                );
            }

            String assignedTeamId = "";

            if (incident.getAssignedTeam() != null) {
                assignedTeamId =
                        incident.getAssignedTeam().getTeamId();
            }

            String[] row = {
                    incident.getIncidentId(),
                    incident.getAnimal().getAnimalId(),
                    String.valueOf(incident.getNumberOfAnimals()),
                    incident.getLocation(),
                    String.valueOf(incident.isImmediateDanger()),
                    incident.getEnvironmentalRisk(),
                    incident.getPriority().name(),
                    incident.getStatus().name(),
                    incident.getReportedBy().getPersonId(),
                    incident.getReportedAt().toString(),
                    assignedTeamId
            };

            rows.add(row);
        }

        CsvUtil.writeCsv(filePath, rows);
    }

    /*
     * REFERENCE-BASED LOAD METHOD
     * Resolves animal, person and team references.
     *
     * Supports Reporter, RescueOfficer and RescueCoordinator.
     */
    public List<RescueIncident> loadIncidents(
            Path filePath,
            List<Animal> animals,
            List<? extends Person> reporters,
            List<RescueTeam> teams
    ) throws IOException {

        if (animals == null || reporters == null || teams == null) {
            throw new IllegalArgumentException(
                    "Animal, person and team lists cannot be null."
            );
        }

        Map<String, Animal> animalMap = new HashMap<>();
        Map<String, Person> personMap = new HashMap<>();
        Map<String, RescueTeam> teamMap = new HashMap<>();

        // Build animal lookup.
        for (Animal animal : animals) {

            if (animal == null) {
                throw new IOException(
                        "Animal list contains a null record."
                );
            }

            String key = animal.getAnimalId()
                    .toLowerCase(Locale.ROOT);

            if (animalMap.putIfAbsent(key, animal) != null) {
                throw new IOException(
                        "Duplicate animal ID: " + animal.getAnimalId()
                );
            }
        }

        // Build person lookup.
        for (Person person : reporters) {

            if (person == null) {
                throw new IOException(
                        "Person list contains a null record."
                );
            }

            String key = person.getPersonId()
                    .toLowerCase(Locale.ROOT);

            if (personMap.putIfAbsent(key, person) != null) {
                throw new IOException(
                        "Duplicate person ID: " + person.getPersonId()
                );
            }
        }

        // Build team lookup.
        for (RescueTeam team : teams) {

            if (team == null) {
                throw new IOException(
                        "Team list contains a null record."
                );
            }

            String key = team.getTeamId()
                    .toLowerCase(Locale.ROOT);

            if (teamMap.putIfAbsent(key, team) != null) {
                throw new IOException(
                        "Duplicate team ID: " + team.getTeamId()
                );
            }
        }

        List<String[]> rows = CsvUtil.readCsv(filePath);
        List<RescueIncident> incidents = new ArrayList<>();

        if (rows.isEmpty()) {
            throw new IOException("Incident CSV is empty.");
        }

        if (!Arrays.equals(rows.get(0), REFERENCE_HEADERS)) {
            throw new IOException(
                    "Invalid reference-based incident CSV headers."
            );
        }

        Set<String> incidentIds = new HashSet<>();

        for (int i = 1; i < rows.size(); i++) {

            String[] row = rows.get(i);

            if (row.length != REFERENCE_HEADERS.length) {
                throw new IOException(
                        "Invalid incident CSV row at line " + (i + 1)
                );
            }

            try {

                String incidentId = row[0];

                if (!incidentIds.add(
                        incidentId.toLowerCase(Locale.ROOT))) {

                    throw new IOException(
                            "Duplicate incident ID at row " + (i + 1)
                    );
                }

                // Resolve animal reference.
                Animal animal = animalMap.get(
                        row[1].toLowerCase(Locale.ROOT)
                );

                if (animal == null) {
                    throw new IOException(
                            "Animal ID not found at incident CSV row "
                                    + (i + 1) + ": " + row[1]
                    );
                }

                // Resolve reporting person reference.
                Person reportedBy = personMap.get(
                        row[8].toLowerCase(Locale.ROOT)
                );

                if (reportedBy == null) {
                    throw new IOException(
                            "Reporting person ID not found at incident CSV row "
                                    + (i + 1) + ": " + row[8]
                    );
                }

                RescueIncident incident = new RescueIncident(
                        incidentId,
                        animal,
                        Integer.parseInt(row[2]),
                        row[3],
                        parseBoolean(row[4]),
                        row[5],
                        reportedBy
                );

                incident.setPriority(
                        PriorityLevel.fromString(row[6])
                );

                incident.setStatus(
                        IncidentStatus.fromString(row[7])
                );

                incident.setReportedAt(
                        LocalDateTime.parse(row[9])
                );

                // Resolve assigned team reference.
                String assignedTeamId = row[10];

                if (!assignedTeamId.isBlank()) {

                    RescueTeam assignedTeam = teamMap.get(
                            assignedTeamId.toLowerCase(Locale.ROOT)
                    );

                    if (assignedTeam == null) {
                        throw new IOException(
                                "Team ID not found at incident CSV row "
                                        + (i + 1) + ": " + assignedTeamId
                        );
                    }

                    incident.setAssignedTeam(assignedTeam);
                    assignedTeam.addAssignedIncident(incident);
                }

                incidents.add(incident);

            } catch (IllegalArgumentException e) {

                throw new IOException(
                        "Invalid incident data at row " + (i + 1)
                                + ": " + e.getMessage(),
                        e
                );
            }
        }

        return incidents;
    }

    /*
     * Validates boolean values from CSV.
     */
    private boolean parseBoolean(String value) {

        if ("true".equalsIgnoreCase(value)) {
            return true;
        }

        if ("false".equalsIgnoreCase(value)) {
            return false;
        }

        throw new IllegalArgumentException(
                "Value must be true or false."
        );
    }
}
