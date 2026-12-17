
package tests;

import file.IncidentFileManager;
import file.TeamFileManager;
import model.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IncidentFileManagerTest {

    @TempDir
    Path tempDir;

    private Reporter createReporter() {
        return new Reporter(
                "R001",
                "Jane Smith",
                "0771234567",
                "jane@example.com",
                "Public"
        );
    }

    private RescueIncident createIncident() {
        Animal animal = new Animal(
                "A001",
                "Bird",
                "Critical",
                "First Aid"
        );

        RescueIncident incident = new RescueIncident(
                "INC001",
                animal,
                3,
                "Negombo",
                true,
                "High",
                createReporter()
        );

        incident.setPriority(PriorityLevel.HIGH);
        incident.setStatus(IncidentStatus.IN_PROGRESS);

        return incident;
    }

    private RescueTeam createTeam() {
        RescueOfficer officer = new RescueOfficer(
                "O001",
                "David Silva",
                "0771234568",
                "david@example.com",
                "Senior Officer"
        );

        Equipment equipment = new Equipment(
                "E001",
                "First Aid Kit",
                "Medical",
                "Good",
                true
        );

        return new RescueTeam(
                "T001",
                "Bird Rescue Team",
                new ArrayList<>(List.of(officer)),
                List.of("Bird"),
                List.of("First Aid"),
                new ArrayList<>(List.of(equipment)),
                TeamStatus.AVAILABLE,
                3
        );
    }

    @Test
    void testSaveIncidentsCreatesCsvFile() throws IOException {
        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("incidents.csv");

        manager.saveIncidents(List.of(createIncident()), file);

        assertTrue(java.nio.file.Files.exists(file));
    }

    @Test
    void testLoadIncidentSuccessfully() throws IOException {
        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("incidents.csv");

        RescueIncident original = createIncident();

        manager.saveIncidents(List.of(original), file);

        List<RescueIncident> loaded =
                manager.loadIncidents(file, List.of());

        assertEquals(1, loaded.size());
        assertEquals("INC001", loaded.get(0).getIncidentId());
        assertEquals("Negombo", loaded.get(0).getLocation());
    }

    @Test
    void testIncidentDetailsArePreserved() throws IOException {
        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("details.csv");

        RescueIncident original = createIncident();

        manager.saveIncidents(List.of(original), file);

        RescueIncident loaded =
                manager.loadIncidents(file, List.of()).get(0);

        assertEquals("A001", loaded.getAnimal().getAnimalId());
        assertEquals("Bird", loaded.getAnimal().getAnimalCategory());
        assertEquals("Critical", loaded.getAnimal().getCondition());
        assertEquals(
                "First Aid",
                loaded.getAnimal().getSpecialRequirements()
        );

        assertEquals(3, loaded.getNumberOfAnimals());
        assertTrue(loaded.isImmediateDanger());
        assertEquals("High", loaded.getEnvironmentalRisk());

        assertEquals(PriorityLevel.HIGH, loaded.getPriority());
        assertEquals(IncidentStatus.IN_PROGRESS, loaded.getStatus());
    }

    @Test
    void testReporterDetailsArePreserved() throws IOException {
        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("reporter.csv");

        manager.saveIncidents(List.of(createIncident()), file);

        RescueIncident loaded =
                manager.loadIncidents(file, List.of()).get(0);

        assertEquals("R001", loaded.getReporter().getPersonId());
        assertEquals("Jane Smith", loaded.getReporter().getName());
        assertEquals(
                "0771234567",
                loaded.getReporter().getContactNumber()
        );
        assertEquals(
                "jane@example.com",
                loaded.getReporter().getEmail()
        );
        assertEquals("Public", loaded.getReporter().getReporterType());
    }

    @Test
    void testReportedDateIsPreserved() throws IOException {
        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("date.csv");

        RescueIncident original = createIncident();

        manager.saveIncidents(List.of(original), file);

        RescueIncident loaded =
                manager.loadIncidents(file, List.of()).get(0);

        assertEquals(original.getReportedAt(), loaded.getReportedAt());
    }

    @Test
    void testEmptyIncidentListCanBeSavedAndLoaded()
            throws IOException {

        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("empty-incidents.csv");

        manager.saveIncidents(List.of(), file);

        List<RescueIncident> loaded =
                manager.loadIncidents(file, List.of());

        assertTrue(loaded.isEmpty());
    }

    @Test
    void testAssignedTeamRelationshipIsRestored()
            throws IOException {

        IncidentFileManager incidentManager =
                new IncidentFileManager();

        TeamFileManager teamManager = new TeamFileManager();

        Path incidentFile = tempDir.resolve("assigned-incidents.csv");
        Path teamFile = tempDir.resolve("assigned-teams.csv");

        RescueIncident originalIncident = createIncident();
        RescueTeam originalTeam = createTeam();

        originalIncident.setAssignedTeam(originalTeam);
        originalIncident.setStatus(IncidentStatus.ASSIGNED);
        originalTeam.addAssignedIncident(originalIncident);
        originalTeam.setStatus(TeamStatus.ASSIGNED);

        teamManager.saveTeams(List.of(originalTeam), teamFile);
        incidentManager.saveIncidents(
                List.of(originalIncident), incidentFile
        );

        List<RescueTeam> loadedTeams =
                teamManager.loadTeams(teamFile);

        List<RescueIncident> loadedIncidents =
                incidentManager.loadIncidents(
                        incidentFile, loadedTeams
                );

        RescueIncident loadedIncident = loadedIncidents.get(0);
        RescueTeam loadedTeam = loadedTeams.get(0);

        assertSame(loadedTeam, loadedIncident.getAssignedTeam());
        assertEquals(1, loadedTeam.getCurrentWorkload());
        assertEquals(TeamStatus.ASSIGNED, loadedTeam.getStatus());
    }

    @Test
    void testMultipleIncidentsArePreserved() throws IOException {
        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("multiple-incidents.csv");

        RescueIncident first = createIncident();

        Animal animal = new Animal(
                "A002", "Cat", "Injured", "Transport"
        );

        RescueIncident second = new RescueIncident(
                "INC002",
                animal,
                1,
                "Colombo",
                false,
                "Low",
                createReporter()
        );

        manager.saveIncidents(List.of(first, second), file);

        List<RescueIncident> loaded =
                manager.loadIncidents(file, List.of());

        assertEquals(2, loaded.size());
        assertEquals("INC001", loaded.get(0).getIncidentId());
        assertEquals("INC002", loaded.get(1).getIncidentId());
    }


    @Test
    void testSaveAndLoadIncidentsWithReferences()
            throws IOException {

        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("incident-references.csv");

        RescueIncident original = createIncident();

        manager.saveIncidentsWithReferences(
                List.of(original),
                file
        );

        List<RescueIncident> loaded = manager.loadIncidents(
                file,
                List.of(original.getAnimal()),
                List.of(original.getReporter()),
                List.of()
        );

        assertEquals(1, loaded.size());

        RescueIncident result = loaded.get(0);

        assertEquals("INC001", result.getIncidentId());
        assertSame(original.getAnimal(), result.getAnimal());
        assertSame(original.getReporter(), result.getReporter());

        assertEquals("Negombo", result.getLocation());
        assertEquals(3, result.getNumberOfAnimals());
        assertEquals(PriorityLevel.HIGH, result.getPriority());
        assertEquals(IncidentStatus.IN_PROGRESS, result.getStatus());
    }

    @Test
    void testLoadIncidentsFailsForMissingAnimalReference()
            throws IOException {

        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("missing-animal.csv");

        RescueIncident original = createIncident();

        manager.saveIncidentsWithReferences(
                List.of(original),
                file
        );

        assertThrows(
                IOException.class,
                () -> manager.loadIncidents(
                        file,
                        List.of(),
                        List.of(original.getReporter()),
                        List.of()
                )
        );
    }

    @Test
    void testLoadIncidentsFailsForMissingReporterReference()
            throws IOException {

        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("missing-reporter.csv");

        RescueIncident original = createIncident();

        manager.saveIncidentsWithReferences(
                List.of(original),
                file
        );

        assertThrows(
                IOException.class,
                () -> manager.loadIncidents(
                        file,
                        List.of(original.getAnimal()),
                        List.of(),
                        List.of()
                )
        );
    }

    @Test
    void testAssignedTeamReferenceIsRestored()
            throws IOException {

        IncidentFileManager manager = new IncidentFileManager();
        Path file = tempDir.resolve("team-reference.csv");

        RescueIncident original = createIncident();
        RescueTeam originalTeam = createTeam();

        original.setAssignedTeam(originalTeam);

        originalTeam.addAssignedIncident(original);

        original.setStatus(IncidentStatus.ASSIGNED);

        manager.saveIncidentsWithReferences(
                List.of(original),
                file
        );

        // Use a fresh team to restore the relationship.
        RescueTeam loadedTeam = createTeam();

        List<RescueIncident> loaded = manager.loadIncidents(
                file,
                List.of(original.getAnimal()),
                List.of(original.getReporter()),
                List.of(loadedTeam)
        );

        assertEquals(1, loaded.size());
        assertSame(loadedTeam, loaded.get(0).getAssignedTeam());
        assertEquals(1, loadedTeam.getCurrentWorkload());
    }


    @Test
    void testLoadIncidentsRejectsIncorrectHeaders() throws IOException {

        Path file = tempDir.resolve("wrong-incident-headers.csv");

        Files.writeString(
                file,
                "id,animal,location,status\n" +
                        "I001,AN001,Colombo,PENDING_ASSIGNMENT\n"
        );

        IncidentFileManager manager = new IncidentFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadIncidents(
                        file,
                        List.of(),
                        List.of(),
                        List.of()
                )
        );
    }

    @Test
    void testLoadIncidentsRejectsMissingColumns() throws IOException {

        Path file = tempDir.resolve("missing-incident-columns.csv");

        Files.writeString(
                file,
                "incidentId,animalId,numberOfAnimals,location,immediateDanger,environmentalRisk,priority,status,reporterId,reportedAt,assignedTeamId\n" +
                        "I001,AN001,1,Colombo,false,Low,HIGH,PENDING_ASSIGNMENT,R001,2026-01-01T10:00:00\n"
        );

        IncidentFileManager manager = new IncidentFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadIncidents(
                        file,
                        List.of(),
                        List.of(),
                        List.of()
                )
        );
    }

    @Test
    void testLoadIncidentsRejectsDuplicateIncidentIDs() throws IOException {

        IncidentFileManager manager = new IncidentFileManager();

        Path file = tempDir.resolve("duplicate-incidents.csv");

        Animal animal = new Animal(
                "AN001",
                "Bird",
                "Injured",
                "Wing injury"
        );

        Reporter reporter = new Reporter(
                "R001",
                "John Smith",
                "0771234567",
                "john@example.com",
                "Public"
        );

        RescueIncident incident = new RescueIncident(
                "I001",
                animal,
                1,
                "Colombo",
                false,
                "Low",
                reporter
        );

        manager.saveIncidentsWithReferences(
                List.of(incident),
                file
        );

        List<String> lines = Files.readAllLines(file);

        // Duplicate the existing incident record.
        lines.add(lines.get(1));

        Files.write(file, lines);

        assertThrows(
                IOException.class,
                () -> manager.loadIncidents(
                        file,
                        List.of(animal),
                        List.of(reporter),
                        List.of()
                )
        );
    }

    @Test
    void testLoadIncidentsRejectsMissingAssignedTeamReference()
            throws IOException {

        IncidentFileManager manager = new IncidentFileManager();

        Path file = tempDir.resolve("missing-team-reference.csv");

        Animal animal = new Animal(
                "AN001",
                "Bird",
                "Injured",
                "Wing injury"
        );

        Reporter reporter = new Reporter(
                "R001",
                "John Smith",
                "0771234567",
                "john@example.com",
                "Public"
        );

        RescueTeam team = new RescueTeam(
                "T001",
                "Bird Rescue Team",
                new ArrayList<>(),
                List.of("Bird"),
                List.of("First Aid"),
                new ArrayList<>(),
                TeamStatus.AVAILABLE,
                3
        );

        RescueIncident incident = new RescueIncident(
                "I001",
                animal,
                1,
                "Colombo",
                false,
                "Low",
                reporter
        );

        incident.setAssignedTeam(team);

        manager.saveIncidentsWithReferences(
                List.of(incident),
                file
        );

        // Deliberately omit the assigned team from the master list.
        assertThrows(
                IOException.class,
                () -> manager.loadIncidents(
                        file,
                        List.of(animal),
                        List.of(reporter),
                        List.of()
                )
        );
    }


}
