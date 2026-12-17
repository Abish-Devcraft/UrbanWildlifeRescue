
package tests;

import model.Animal;
import model.Reporter;
import model.RescueIncident;
import model.IncidentStatus;
import model.PriorityLevel;
import exception.InvalidIncidentException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RescueIncidentTest {

    private Reporter createReporter() {
        return new Reporter(
                "R001",
                "John Smith",
                "0771234567",
                "john@example.com",
                "Public"
        );
    }

    private Animal createAnimal() {
        return new Animal(
                "A001",
                "Bird",
                "Critical",
                "First Aid"
        );
    }

    private RescueIncident createIncident() {
        return new RescueIncident(
                "INC001",
                createAnimal(),
                2,
                "Negombo",
                true,
                "High",
                createReporter()
        );
    }

    @Test
    void testValidIncidentCreation() {

        RescueIncident incident = createIncident();

        assertEquals("INC001", incident.getIncidentId());
        assertEquals("Bird", incident.getAnimal().getAnimalCategory());
        assertEquals(2, incident.getNumberOfAnimals());
        assertEquals("Negombo", incident.getLocation());
        assertTrue(incident.isImmediateDanger());
        assertEquals("High", incident.getEnvironmentalRisk());
        assertNotNull(incident.getReporter());
        assertNotNull(incident.getReportedAt());
    }

    @Test
    void testDefaultIncidentStatus() {

        RescueIncident incident = createIncident();

        assertEquals(
                IncidentStatus.PENDING_ASSIGNMENT,
                incident.getStatus()
        );
    }

    @Test
    void testDefaultPriority() {

        RescueIncident incident = createIncident();

        assertEquals(
                PriorityLevel.NOT_ASSESSED,
                incident.getPriority()
        );
    }

    @Test
    void testEmptyIncidentId() {

        assertThrows(InvalidIncidentException.class, () -> {
            new RescueIncident(
                    "",
                    createAnimal(),
                    2,
                    "Negombo",
                    true,
                    "High",
                    createReporter()
            );
        });
    }

    @Test
    void testNullAnimal() {

        assertThrows(InvalidIncidentException.class, () -> {
            new RescueIncident(
                    "INC002",
                    null,
                    2,
                    "Negombo",
                    true,
                    "High",
                    createReporter()
            );
        });
    }

    @Test
    void testInvalidNumberOfAnimals() {

        assertThrows(InvalidIncidentException.class, () -> {
            new RescueIncident(
                    "INC003",
                    createAnimal(),
                    0,
                    "Negombo",
                    true,
                    "High",
                    createReporter()
            );
        });
    }

    @Test
    void testEmptyLocation() {

        assertThrows(InvalidIncidentException.class, () -> {
            new RescueIncident(
                    "INC004",
                    createAnimal(),
                    2,
                    "",
                    true,
                    "High",
                    createReporter()
            );
        });
    }

    @Test
    void testEmptyEnvironmentalRisk() {

        assertThrows(InvalidIncidentException.class, () -> {
            new RescueIncident(
                    "INC005",
                    createAnimal(),
                    2,
                    "Negombo",
                    true,
                    "",
                    createReporter()
            );
        });
    }

    @Test
    void testNullReporter() {

        assertThrows(InvalidIncidentException.class, () -> {
            new RescueIncident(
                    "INC006",
                    createAnimal(),
                    2,
                    "Negombo",
                    true,
                    "High",
                    null
            );
        });
    }

    @Test
    void testUpdateIncidentStatus() {

        RescueIncident incident = createIncident();

        incident.setStatus(IncidentStatus.IN_PROGRESS);

        assertEquals(
                IncidentStatus.IN_PROGRESS,
                incident.getStatus()
        );
    }

    @Test
    void testUpdatePriority() {

        RescueIncident incident = createIncident();

        incident.setPriority(PriorityLevel.HIGH);

        assertEquals(
                PriorityLevel.HIGH,
                incident.getPriority()
        );
    }

    @Test
    void testRejectNullStatus() {

        RescueIncident incident = createIncident();

        assertThrows(InvalidIncidentException.class, () -> {
            incident.setStatus(null);
        });
    }

    @Test
    void testRejectNullPriority() {

        RescueIncident incident = createIncident();

        assertThrows(InvalidIncidentException.class, () -> {
            incident.setPriority(null);
        });
    }

    @Test
    void testUpdateLocation() {

        RescueIncident incident = createIncident();

        incident.setLocation("Colombo");

        assertEquals("Colombo", incident.getLocation());
    }

    @Test
    void testRejectEmptyLocationUpdate() {

        RescueIncident incident = createIncident();

        assertThrows(InvalidIncidentException.class, () -> {
            incident.setLocation("");
        });
    }
}
