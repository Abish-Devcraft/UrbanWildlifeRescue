
package tests;

import model.*;
import exception.InvalidTeamException;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RescueTeamTest {

    private RescueTeam createTeam() {
        return new RescueTeam(
                "T001",
                "Bird Rescue Team",
                new ArrayList<>(),
                List.of("Bird"),
                List.of("First Aid"),
                new ArrayList<>(),
                TeamStatus.AVAILABLE,
                2
        );
    }

    private RescueOfficer createOfficer() {
        return new RescueOfficer(
                "O001",
                "John Smith",
                "0771234567",
                "john@example.com",
                "Senior Officer"
        );
    }

    private RescueIncident createIncident() {
        Animal animal = new Animal(
                "A001", "Bird", "Critical", "First Aid"
        );

        Reporter reporter = new Reporter(
                "R001",
                "Jane Smith",
                "0771234568",
                "jane@example.com",
                "Public"
        );

        return new RescueIncident(
                "INC001",
                animal,
                2,
                "Negombo",
                true,
                "High",
                reporter
        );
    }

    @Test
    void testValidTeamCreation() {
        RescueTeam team = createTeam();

        assertEquals("T001", team.getTeamId());
        assertEquals("Bird Rescue Team", team.getTeamName());
        assertEquals(TeamStatus.AVAILABLE, team.getStatus());
        assertEquals(2, team.getMaxSimultaneousIncidents());
    }

    @Test
    void testEmptyTeamId() {
        assertThrows(InvalidTeamException.class, () ->
                new RescueTeam(
                        "", "Bird Rescue Team",
                        new ArrayList<>(), List.of("Bird"),
                        List.of("First Aid"), new ArrayList<>(),
                        TeamStatus.AVAILABLE, 2
                )
        );
    }

    @Test
    void testEmptyTeamName() {
        assertThrows(InvalidTeamException.class, () ->
                new RescueTeam(
                        "T002", "",
                        new ArrayList<>(), List.of("Bird"),
                        List.of("First Aid"), new ArrayList<>(),
                        TeamStatus.AVAILABLE, 2
                )
        );
    }

    @Test
    void testNullTeamStatus() {
        assertThrows(InvalidTeamException.class, () ->
                new RescueTeam(
                        "T003", "Animal Rescue Team",
                        new ArrayList<>(), List.of("Bird"),
                        List.of("First Aid"), new ArrayList<>(),
                        null, 2
                )
        );
    }

    @Test
    void testInvalidTeamCapacity() {
        assertThrows(InvalidTeamException.class, () ->
                new RescueTeam(
                        "T004", "Animal Rescue Team",
                        new ArrayList<>(), List.of("Bird"),
                        List.of("First Aid"), new ArrayList<>(),
                        TeamStatus.AVAILABLE, 0
                )
        );
    }

    @Test
    void testNullTeamMembersList() {
        assertThrows(InvalidTeamException.class, () ->
                new RescueTeam(
                        "T005", "Animal Rescue Team",
                        null, List.of("Bird"),
                        List.of("First Aid"), new ArrayList<>(),
                        TeamStatus.AVAILABLE, 2
                )
        );
    }

    @Test
    void testAddMember() {
        RescueTeam team = createTeam();
        RescueOfficer officer = createOfficer();

        team.addMember(officer);

        assertEquals(1, team.getMembers().size());
        assertEquals("O001",
                team.getMembers().get(0).getPersonId());
    }

    @Test
    void testRejectNullMember() {
        RescueTeam team = createTeam();

        assertThrows(InvalidTeamException.class, () ->
                team.addMember(null)
        );
    }

    @Test
    void testRejectDuplicateMember() {
        RescueTeam team = createTeam();

        team.addMember(createOfficer());

        RescueOfficer duplicate = new RescueOfficer(
                "O001",
                "Another Officer",
                "0771234569",
                "another@example.com",
                "Officer"
        );

        assertThrows(InvalidTeamException.class, () ->
                team.addMember(duplicate)
        );
    }

    @Test
    void testUpdateTeamStatus() {
        RescueTeam team = createTeam();

        team.setStatus(TeamStatus.UNAVAILABLE);

        assertEquals(TeamStatus.UNAVAILABLE, team.getStatus());
    }

    @Test
    void testRejectNullStatusUpdate() {
        RescueTeam team = createTeam();

        assertThrows(InvalidTeamException.class, () ->
                team.setStatus(null)
        );
    }

    @Test
    void testRejectInvalidCapacityUpdate() {
        RescueTeam team = createTeam();

        assertThrows(InvalidTeamException.class, () ->
                team.setMaxSimultaneousIncidents(0)
        );
    }

    @Test
    void testAddAssignedIncident() {
        RescueTeam team = createTeam();

        team.addAssignedIncident(createIncident());

        assertEquals(1, team.getCurrentWorkload());
        assertEquals(1, team.getAssignedIncidents().size());
    }

    @Test
    void testRejectIncidentBeyondCapacity() {
        RescueTeam team = createTeam();

        team.setMaxSimultaneousIncidents(1);
        team.addAssignedIncident(createIncident());

        RescueIncident secondIncident = createIncident();

        assertThrows(InvalidTeamException.class, () ->
                team.addAssignedIncident(secondIncident)
        );
    }

    @Test
    void testRejectDuplicateAssignedIncident() {
        RescueTeam team = createTeam();
        RescueIncident incident = createIncident();

        team.addAssignedIncident(incident);

        assertThrows(InvalidTeamException.class, () ->
                team.addAssignedIncident(incident)
        );
    }
}

