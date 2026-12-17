
package tests;

import model.*;
import org.junit.jupiter.api.Test;
import service.IncidentManager;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RescueWorkflowIntegrationTest {

    @Test
    void testCompleteRescueWorkflow() {

        // STEP 1: Create the incident manager
        IncidentManager manager = new IncidentManager();

        // STEP 2: Create a reporter
        Reporter reporter = new Reporter(
                "R001",
                "John Smith",
                "0771234567",
                "john@example.com",
                "Public"
        );

        // STEP 3: Create an animal
        Animal animal = new Animal(
                "A001",
                "Bird",
                "Critical",
                "First Aid"
        );

        // STEP 4: Create a rescue incident
        RescueIncident incident = new RescueIncident(
                "INC001",
                animal,
                3,
                "Negombo",
                true,
                "High",
                reporter
        );

        // STEP 5: Register the incident
        manager.addIncident(incident);

        assertEquals(1, manager.getAllIncidents().size());

        // STEP 6: Verify automatic priority calculation
        assertEquals(PriorityLevel.CRITICAL, incident.getPriority());

        // STEP 7: Create a rescue officer
        RescueOfficer officer = new RescueOfficer(
                "O001",
                "David Silva",
                "0771234568",
                "david@example.com",
                "Senior Officer"
        );

        // STEP 8: Create equipment
        Equipment equipment = new Equipment(
                "E001",
                "First Aid Kit",
                "Medical",
                "Good",
                true
        );

        // STEP 9: Create a rescue team
        RescueTeam team = new RescueTeam(
                "T001",
                "Bird Rescue Team",
                new ArrayList<>(List.of(officer)),
                List.of("Bird"),
                List.of("First Aid", "Animal Handling"),
                new ArrayList<>(List.of(equipment)),
                TeamStatus.AVAILABLE,
                2
        );

        // STEP 10: Register the team
        manager.addTeam(team);

        assertEquals(1, manager.getAllTeams().size());

        // STEP 11: Find suitable teams
        List<RescueTeam> suitableTeams =
                manager.findTeamsForIncident(incident);

        assertTrue(suitableTeams.contains(team));

        // STEP 12: Assign the rescue team
        assertTrue(manager.assignTeam(incident, team));

        assertSame(team, incident.getAssignedTeam());
        assertEquals(IncidentStatus.ASSIGNED, incident.getStatus());
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());
        assertEquals(1, team.getCurrentWorkload());

        // STEP 13: Start rescue operation
        manager.updateIncidentStatus(
                incident, IncidentStatus.IN_PROGRESS
        );

        assertEquals(
                IncidentStatus.IN_PROGRESS,
                incident.getStatus()
        );

        // STEP 14: Complete rescue operation
        manager.updateIncidentStatus(
                incident, IncidentStatus.COMPLETED
        );

        // STEP 15: Verify final state
        assertEquals(
                IncidentStatus.COMPLETED,
                incident.getStatus()
        );

        assertNull(incident.getAssignedTeam());

        assertEquals(0, team.getCurrentWorkload());

        assertEquals(TeamStatus.AVAILABLE, team.getStatus());
    }

    @Test
    void testIncidentCanBeCancelledAfterAssignment() {

        IncidentManager manager = new IncidentManager();

        Reporter reporter = new Reporter(
                "R002",
                "Jane Smith",
                "0771234569",
                "jane@example.com",
                "Public"
        );

        Animal animal = new Animal(
                "A002",
                "Bird",
                "Injured",
                ""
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
                "T002",
                "Bird Rescue Team",
                new ArrayList<>(),
                List.of("Bird"),
                new ArrayList<>(),
                new ArrayList<>(),
                TeamStatus.AVAILABLE,
                1
        );

        manager.addIncident(incident);
        manager.addTeam(team);

        assertTrue(manager.assignTeam(incident, team));

        manager.updateIncidentStatus(
                incident, IncidentStatus.CANCELLED
        );

        assertEquals(IncidentStatus.CANCELLED, incident.getStatus());
        assertNull(incident.getAssignedTeam());
        assertEquals(0, team.getCurrentWorkload());
        assertEquals(TeamStatus.AVAILABLE, team.getStatus());
    }
}
