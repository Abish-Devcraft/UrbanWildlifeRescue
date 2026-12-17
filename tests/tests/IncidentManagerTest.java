
package tests;

import exception.*;
import model.*;
import org.junit.jupiter.api.Test;
import service.IncidentManager;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IncidentManagerTest {

    private IncidentManager createManager() {
        return new IncidentManager();
    }

    private RescueIncident createIncident() {
        Animal animal = new Animal(
                "A001", "Bird", "Injured", "First Aid"
        );

        Reporter reporter = new Reporter(
                "R001", "John Smith", "0771234567",
                "john@example.com", "Public"
        );

        return new RescueIncident(
                "INC001", animal, 2, "Negombo",
                true, "High", reporter
        );
    }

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

    @Test
    void testAddIncidentSuccessfully() {
        IncidentManager manager = createManager();
        RescueIncident incident = createIncident();

        manager.addIncident(incident);

        assertEquals(1, manager.getAllIncidents().size());
    }

    @Test
    void testAddNullIncidentRejected() {
        IncidentManager manager = createManager();

        assertThrows(InvalidIncidentException.class,
                () -> manager.addIncident(null));
    }

    @Test
    void testDuplicateIncidentRejected() {
        IncidentManager manager = createManager();

        manager.addIncident(createIncident());

        assertThrows(InvalidIncidentException.class,
                () -> manager.addIncident(createIncident()));
    }

    @Test
    void testAddTeamSuccessfully() {
        IncidentManager manager = createManager();

        manager.addTeam(createTeam());

        assertEquals(1, manager.getAllTeams().size());
    }

    @Test
    void testAddNullTeamRejected() {
        IncidentManager manager = createManager();

        assertThrows(InvalidTeamException.class,
                () -> manager.addTeam(null));
    }

    @Test
    void testDuplicateTeamRejected() {
        IncidentManager manager = createManager();

        manager.addTeam(createTeam());

        assertThrows(InvalidTeamException.class,
                () -> manager.addTeam(createTeam()));
    }

    @Test
    void testFindIncidentById() {
        IncidentManager manager = createManager();
        RescueIncident incident = createIncident();

        manager.addIncident(incident);

        assertSame(incident, manager.getIncidentById("INC001"));
    }

    @Test
    void testFindIncidentByIdCaseInsensitive() {
        IncidentManager manager = createManager();

        manager.addIncident(createIncident());

        assertNotNull(manager.getIncidentById("inc001"));
    }

    @Test
    void testEmptyIncidentIdRejected() {
        IncidentManager manager = createManager();

        assertThrows(InvalidIncidentException.class,
                () -> manager.getIncidentById(" "));
    }

    @Test
    void testUnknownIncidentIdRejected() {
        IncidentManager manager = createManager();

        assertThrows(IncidentNotFoundException.class,
                () -> manager.getIncidentById("INC999"));
    }

    @Test
    void testGetPendingIncidents() {
        IncidentManager manager = createManager();

        manager.addIncident(createIncident());

        assertEquals(1, manager.getPendingIncidents().size());
    }

    @Test
    void testFindSuitableTeams() {
        IncidentManager manager = createManager();

        RescueIncident incident = createIncident();
        RescueTeam team = createTeam();

        manager.addIncident(incident);
        manager.addTeam(team);

        assertTrue(manager.findTeamsForIncident(incident).contains(team));
    }

    @Test
    void testFindTeamsWithNullIncidentRejected() {
        IncidentManager manager = createManager();

        assertThrows(InvalidIncidentException.class,
                () -> manager.findTeamsForIncident(null));
    }

    @Test
    void testAssignTeamSuccessfully() {
        IncidentManager manager = createManager();

        RescueIncident incident = createIncident();
        RescueTeam team = createTeam();

        manager.addIncident(incident);
        manager.addTeam(team);

        assertTrue(manager.assignTeam(incident, team));
        assertSame(team, incident.getAssignedTeam());
        assertEquals(IncidentStatus.ASSIGNED, incident.getStatus());
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());
        assertEquals(1, team.getCurrentWorkload());
    }

    @Test
    void testAssignAlreadyAssignedIncidentRejected() {
        IncidentManager manager = createManager();

        RescueIncident incident = createIncident();
        RescueTeam team = createTeam();

        manager.addIncident(incident);
        manager.addTeam(team);

        assertTrue(manager.assignTeam(incident, team));
        assertFalse(manager.assignTeam(incident, team));
    }

    @Test
    void testAssignUnregisteredIncidentRejected() {
        IncidentManager manager = createManager();

        assertThrows(IncidentNotFoundException.class,
                () -> manager.assignTeam(createIncident(), createTeam()));
    }

    @Test
    void testAssignUnregisteredTeamRejected() {
        IncidentManager manager = createManager();

        RescueIncident incident = createIncident();
        manager.addIncident(incident);

        assertThrows(InvalidTeamException.class,
                () -> manager.assignTeam(incident, createTeam()));
    }

    @Test
    void testUnsuitableTeamNotAssigned() {
        IncidentManager manager = createManager();

        RescueIncident incident = createIncident();

        RescueTeam unsuitableTeam = new RescueTeam(
                "T002",
                "Cat Rescue Team",
                new ArrayList<>(),
                List.of("Cat"),
                List.of("First Aid"),
                new ArrayList<>(),
                TeamStatus.AVAILABLE,
                2
        );

        manager.addIncident(incident);
        manager.addTeam(unsuitableTeam);

        assertFalse(manager.assignTeam(incident, unsuitableTeam));
        assertNull(incident.getAssignedTeam());
    }

    @Test
    void testCompleteIncidentReleasesTeam() {
        IncidentManager manager = createManager();

        RescueIncident incident = createIncident();
        RescueTeam team = createTeam();

        manager.addIncident(incident);
        manager.addTeam(team);
        manager.assignTeam(incident, team);

        manager.updateIncidentStatus(
                incident, IncidentStatus.COMPLETED
        );

        assertEquals(IncidentStatus.COMPLETED, incident.getStatus());
        assertNull(incident.getAssignedTeam());
        assertEquals(0, team.getCurrentWorkload());
        assertEquals(TeamStatus.AVAILABLE, team.getStatus());
    }

    @Test
    void testCancelIncidentReleasesTeam() {
        IncidentManager manager = createManager();

        RescueIncident incident = createIncident();
        RescueTeam team = createTeam();

        manager.addIncident(incident);
        manager.addTeam(team);
        manager.assignTeam(incident, team);

        manager.updateIncidentStatus(
                incident, IncidentStatus.CANCELLED
        );

        assertEquals(IncidentStatus.CANCELLED, incident.getStatus());
        assertNull(incident.getAssignedTeam());
        assertEquals(0, team.getCurrentWorkload());
        assertEquals(TeamStatus.AVAILABLE, team.getStatus());
    }

    @Test
    void testUpdateStatusByIncidentId() {
        IncidentManager manager = createManager();

        manager.addIncident(createIncident());

        manager.updateIncidentStatus(
                "INC001", IncidentStatus.IN_PROGRESS
        );

        assertEquals(
                IncidentStatus.IN_PROGRESS,
                manager.getIncidentById("INC001").getStatus()
        );
    }

    @Test
    void testNullIncidentStatusUpdateRejected() {
        IncidentManager manager = createManager();
        RescueIncident incident = createIncident();

        manager.addIncident(incident);

        assertThrows(InvalidIncidentException.class,
                () -> manager.updateIncidentStatus(
                        incident, null
                ));
    }

    @Test
    void testNullIncidentStatusUpdateByIdRejected() {
        IncidentManager manager = createManager();

        manager.addIncident(createIncident());

        assertThrows(InvalidIncidentException.class,
                () -> manager.updateIncidentStatus(
                        "INC001", null
                ));
    }


    @Test
    void testAssignUnavailableTeamThrowsException() {
        IncidentManager manager = createManager();

        RescueIncident incident = createIncident();

        RescueTeam team = new RescueTeam(
                "T002",
                "Unavailable Bird Team",
                new ArrayList<>(),
                List.of("Bird"),
                List.of("First Aid"),
                new ArrayList<>(),
                TeamStatus.UNAVAILABLE,
                2
        );

        manager.addIncident(incident);
        manager.addTeam(team);

        assertThrows(
                TeamUnavailableException.class,
                () -> manager.assignTeam(incident, team)
        );
    }



    @Test
    void testAssignTeamAtCapacityThrowsException() {
        IncidentManager manager = createManager();

        RescueIncident incident = createIncident();
        RescueTeam team = createTeam();

        // Fill the team to its actual maximum capacity.
        while (team.getCurrentWorkload()
                < team.getMaxSimultaneousIncidents()) {

            team.addAssignedIncident(createIncident());
        }

        manager.addIncident(incident);
        manager.addTeam(team);

        assertEquals(
                team.getMaxSimultaneousIncidents(),
                team.getCurrentWorkload()
        );

        assertThrows(
                TeamUnavailableException.class,
                () -> manager.assignTeam(incident, team)
        );
    }


    @Test
    void testMissingRequiredEquipmentThrowsException() {
        IncidentManager manager = createManager();

        Animal animal = new Animal(
                "A002",
                "Bird",
                "Injured",
                "First Aid"
        );

        Reporter reporter = new Reporter(
                "R002",
                "Jane Smith",
                "0771234568",
                "jane@example.com",
                "Public"
        );

        RescueIncident incident = new RescueIncident(
                "INC002",
                animal,
                1,
                "Colombo",
                false,
                "Low",
                reporter
        );

        RescueTeam team = new RescueTeam(
                "T003",
                "Bird Team",
                new ArrayList<>(),
                List.of("Bird"),
                List.of("Transport"),
                new ArrayList<>(),
                TeamStatus.AVAILABLE,
                2
        );

        manager.addIncident(incident);
        manager.addTeam(team);

        assertThrows(
                MissingEquipmentException.class,
                () -> manager.assignTeam(incident, team)
        );
    }

}
