
package tests;

import file.TeamFileManager;
import model.Equipment;
import model.RescueOfficer;
import model.RescueTeam;
import model.TeamStatus;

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

class TeamFileManagerTest {

    @TempDir
    Path tempDir;

    private RescueTeam createTeam() {

        RescueOfficer officer = new RescueOfficer(
                "O001",
                "David Silva",
                "0771234567",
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
                List.of("Bird", "Parrot"),
                List.of("First Aid", "Animal Handling"),
                new ArrayList<>(List.of(equipment)),
                TeamStatus.AVAILABLE,
                3
        );
    }

    @Test
    void testSaveTeamsCreatesCsvFile() throws IOException {
        TeamFileManager manager = new TeamFileManager();
        Path file = tempDir.resolve("teams.csv");

        manager.saveTeams(List.of(createTeam()), file);

        assertTrue(java.nio.file.Files.exists(file));
    }

    @Test
    void testLoadTeamsSuccessfully() throws IOException {
        TeamFileManager manager = new TeamFileManager();
        Path file = tempDir.resolve("teams.csv");

        manager.saveTeams(List.of(createTeam()), file);

        List<RescueTeam> loaded = manager.loadTeams(file);

        assertEquals(1, loaded.size());
        assertEquals("T001", loaded.get(0).getTeamId());
        assertEquals("Bird Rescue Team", loaded.get(0).getTeamName());
    }

    @Test
    void testTeamDetailsArePreserved() throws IOException {
        TeamFileManager manager = new TeamFileManager();
        Path file = tempDir.resolve("teams.csv");

        manager.saveTeams(List.of(createTeam()), file);

        RescueTeam loaded = manager.loadTeams(file).get(0);

        assertEquals(TeamStatus.AVAILABLE, loaded.getStatus());
        assertEquals(3, loaded.getMaxSimultaneousIncidents());

        assertTrue(loaded.getSupportedCategories().contains("Bird"));
        assertTrue(loaded.getSupportedCategories().contains("Parrot"));

        assertTrue(loaded.getSkills().contains("First Aid"));
        assertTrue(loaded.getSkills().contains("Animal Handling"));
    }

    @Test
    void testMembersAndEquipmentArePreserved() throws IOException {
        TeamFileManager manager = new TeamFileManager();
        Path file = tempDir.resolve("teams.csv");

        manager.saveTeams(List.of(createTeam()), file);

        RescueTeam loaded = manager.loadTeams(file).get(0);

        assertEquals(1, loaded.getMembers().size());

        RescueOfficer officer = loaded.getMembers().get(0);

        assertEquals("O001", officer.getPersonId());
        assertEquals("David Silva", officer.getName());
        assertEquals("Senior Officer", officer.getPosition());

        assertEquals(1, loaded.getEquipment().size());

        Equipment equipment = loaded.getEquipment().get(0);

        assertEquals("E001", equipment.getEquipmentId());
        assertEquals("First Aid Kit", equipment.getEquipmentName());
        assertEquals("Medical", equipment.getEquipmentCategory());
        assertTrue(equipment.isAvailable());
    }

    @Test
    void testSaveAndLoadEmptyTeamList() throws IOException {
        TeamFileManager manager = new TeamFileManager();
        Path file = tempDir.resolve("empty-teams.csv");

        manager.saveTeams(List.of(), file);

        List<RescueTeam> loaded = manager.loadTeams(file);

        assertTrue(loaded.isEmpty());
    }

    @Test
    void testMultipleTeamsArePreserved() throws IOException {
        TeamFileManager manager = new TeamFileManager();
        Path file = tempDir.resolve("multiple-teams.csv");

        RescueTeam first = createTeam();

        RescueTeam second = new RescueTeam(
                "T002",
                "Cat Rescue Team",
                new ArrayList<>(),
                List.of("Cat"),
                List.of("Animal Handling"),
                new ArrayList<>(),
                TeamStatus.UNAVAILABLE,
                2
        );

        manager.saveTeams(List.of(first, second), file);

        List<RescueTeam> loaded = manager.loadTeams(file);

        assertEquals(2, loaded.size());
        assertEquals("T001", loaded.get(0).getTeamId());
        assertEquals("T002", loaded.get(1).getTeamId());
        assertEquals(
                TeamStatus.UNAVAILABLE,
                loaded.get(1).getStatus()
        );
    }


    @Test
    void testSaveAndLoadTeamsWithEquipmentReferences()
            throws IOException {

        TeamFileManager manager = new TeamFileManager();
        Path file = tempDir.resolve("teams-references.csv");

        Equipment masterEquipment = new Equipment(
                "E001",
                "First Aid Kit",
                "Medical",
                "Good",
                true
        );

        RescueOfficer officer = new RescueOfficer(
                "O001",
                "David Silva",
                "0771234567",
                "david@example.com",
                "Senior Officer"
        );

        RescueTeam team = new RescueTeam(
                "T001",
                "Bird Rescue Team",
                new ArrayList<>(List.of(officer)),
                List.of("Bird"),
                List.of("First Aid"),
                new ArrayList<>(List.of(masterEquipment)),
                TeamStatus.AVAILABLE,
                3
        );

        manager.saveTeamsWithEquipmentReferences(
                List.of(team),
                file
        );

        List<RescueTeam> loaded = manager.loadTeams(
                file,
                List.of(masterEquipment)
        );

        assertEquals(1, loaded.size());
        assertEquals("T001", loaded.get(0).getTeamId());

        assertEquals(1, loaded.get(0).getEquipment().size());

        Equipment loadedEquipment =
                loaded.get(0).getEquipment().get(0);

        assertEquals("E001", loadedEquipment.getEquipmentId());
        assertEquals("First Aid Kit", loadedEquipment.getEquipmentName());
        assertEquals("Medical", loadedEquipment.getEquipmentCategory());
    }

    @Test
    void testLoadTeamsFailsForMissingEquipmentReference()
            throws IOException {

        TeamFileManager manager = new TeamFileManager();
        Path file = tempDir.resolve("missing-equipment.csv");

        manager.saveTeamsWithEquipmentReferences(
                List.of(createTeam()),
                file
        );

        assertThrows(
                IOException.class,
                () -> manager.loadTeams(file, List.of())
        );
    }

    @Test
    void testSaveAndLoadTeamWithNoEquipmentReferences()
            throws IOException {

        TeamFileManager manager = new TeamFileManager();
        Path file = tempDir.resolve("no-equipment.csv");

        RescueTeam team = new RescueTeam(
                "T003",
                "General Rescue Team",
                new ArrayList<>(),
                List.of("General"),
                List.of("Animal Handling"),
                new ArrayList<>(),
                TeamStatus.AVAILABLE,
                2
        );

        manager.saveTeamsWithEquipmentReferences(
                List.of(team),
                file
        );

        List<RescueTeam> loaded = manager.loadTeams(
                file,
                List.of()
        );

        assertEquals(1, loaded.size());
        assertTrue(loaded.get(0).getEquipment().isEmpty());
    }


    @Test
    void testLoadTeamsRejectsIncorrectHeaders() throws IOException {

        Path file = tempDir.resolve("wrong-team-headers.csv");

        Files.writeString(
                file,
                "id,name,status,maximum\n" +
                        "T001,Rescue Team,AVAILABLE,3\n"
        );

        TeamFileManager manager = new TeamFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadTeams(file, List.of())
        );
    }

    @Test
    void testLoadTeamsRejectsMissingColumns() throws IOException {

        Path file = tempDir.resolve("missing-team-columns.csv");

        Files.writeString(
                file,
                "teamId,teamName,status,maxSimultaneousIncidents,supportedCategories,skills,members,equipment\n" +
                        "T001,Rescue Team,AVAILABLE,3\n"
        );

        TeamFileManager manager = new TeamFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadTeams(file, List.of())
        );
    }

    @Test
    void testLoadTeamsRejectsDuplicateTeamIDs() throws IOException {

        TeamFileManager manager = new TeamFileManager();

        Path file = tempDir.resolve("duplicate-teams.csv");

        RescueTeam team = new RescueTeam(
                "T001",
                "Rescue Team",
                new ArrayList<>(),
                List.of("Bird"),
                List.of("First Aid"),
                new ArrayList<>(),
                TeamStatus.AVAILABLE,
                3
        );

        manager.saveTeamsWithEquipmentReferences(
                List.of(team),
                file
        );

        List<String> lines = Files.readAllLines(file);

        // Add the same team record again.
        lines.add(lines.get(1));

        Files.write(file, lines);

        assertThrows(
                IOException.class,
                () -> manager.loadTeams(file, List.of())
        );
    }

    @Test
    void testLoadTeamsRejectsMissingEquipmentReference()
            throws IOException {

        TeamFileManager manager = new TeamFileManager();

        Path file = tempDir.resolve("missing-equipment-reference.csv");

        Equipment equipment = new Equipment(
                "E001",
                "First Aid Kit",
                "Medical",
                "Good",
                true
        );

        RescueTeam team = new RescueTeam(
                "T001",
                "Rescue Team",
                new ArrayList<>(),
                List.of("Bird"),
                List.of("First Aid"),
                new ArrayList<>(List.of(equipment)),
                TeamStatus.AVAILABLE,
                3
        );

        manager.saveTeamsWithEquipmentReferences(
                List.of(team),
                file
        );

        // Equipment E001 is deliberately not supplied.
        assertThrows(
                IOException.class,
                () -> manager.loadTeams(file, List.of())
        );
    }


}
