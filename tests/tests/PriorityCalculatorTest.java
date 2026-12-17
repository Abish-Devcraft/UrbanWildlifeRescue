
package tests;

import model.*;
import service.PriorityCalculator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PriorityCalculatorTest {

    private RescueIncident createIncident(
            String condition,
            boolean immediateDanger,
            int numberOfAnimals,
            String risk) {

        Animal animal = new Animal(
                "A001", "Bird", condition, "First Aid"
        );

        Reporter reporter = new Reporter(
                "R001",
                "John Smith",
                "0771234567",
                "john@example.com",
                "Public"
        );

        return new RescueIncident(
                "INC001",
                animal,
                numberOfAnimals,
                "Negombo",
                immediateDanger,
                risk,
                reporter
        );
    }

    @Test
    void testCriticalPriority() {
        PriorityCalculator calculator = new PriorityCalculator();

        RescueIncident incident = createIncident(
                "Critical", true, 5, "High"
        );

        calculator.updateIncidentPriority(incident);

        assertEquals(PriorityLevel.CRITICAL, incident.getPriority());
    }

    @Test
    void testHighPriority() {
        PriorityCalculator calculator = new PriorityCalculator();

        RescueIncident incident = createIncident(
                "Critical", false, 3, "Low"
        );

        calculator.updateIncidentPriority(incident);

        assertEquals(PriorityLevel.HIGH, incident.getPriority());
    }

    @Test
    void testMediumPriority() {
        PriorityCalculator calculator = new PriorityCalculator();

        RescueIncident incident = createIncident(
                "Injured", false, 2, "Medium"
        );

        calculator.updateIncidentPriority(incident);

        assertEquals(PriorityLevel.MEDIUM, incident.getPriority());
    }

    @Test
    void testLowPriority() {
        PriorityCalculator calculator = new PriorityCalculator();

        RescueIncident incident = createIncident(
                "Displaced", false, 1, "Low"
        );

        calculator.updateIncidentPriority(incident);

        assertEquals(PriorityLevel.LOW, incident.getPriority());
    }

    @Test
    void testCriticalConditionScore() {
        PriorityCalculator calculator = new PriorityCalculator();

        RescueIncident incident = createIncident(
                "Critical", true, 5, "High"
        );

        assertEquals(100, calculator.calculateScore(incident));
    }

    @Test
    void testImmediateDangerIncreasesScore() {
        PriorityCalculator calculator = new PriorityCalculator();

        RescueIncident safeIncident = createIncident(
                "Injured", false, 1, "Low"
        );

        RescueIncident dangerousIncident = createIncident(
                "Injured", true, 1, "Low"
        );

        assertTrue(
                calculator.calculateScore(dangerousIncident)
                        > calculator.calculateScore(safeIncident)
        );
    }

    @Test
    void testMoreAnimalsIncreasesScore() {
        PriorityCalculator calculator = new PriorityCalculator();

        RescueIncident oneAnimal = createIncident(
                "Injured", false, 1, "Low"
        );

        RescueIncident manyAnimals = createIncident(
                "Injured", false, 5, "Low"
        );

        assertTrue(
                calculator.calculateScore(manyAnimals)
                        > calculator.calculateScore(oneAnimal)
        );
    }

    @Test
    void testHighEnvironmentalRiskIncreasesScore() {
        PriorityCalculator calculator = new PriorityCalculator();

        RescueIncident lowRisk = createIncident(
                "Injured", false, 1, "Low"
        );

        RescueIncident highRisk = createIncident(
                "Injured", false, 1, "High"
        );

        assertTrue(
                calculator.calculateScore(highRisk)
                        > calculator.calculateScore(lowRisk)
        );
    }
}
