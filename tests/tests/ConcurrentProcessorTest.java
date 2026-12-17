
package tests;

import model.Animal;
import model.Person;
import model.PriorityLevel;
import model.Reporter;
import model.RescueIncident;
import org.junit.jupiter.api.Test;
import service.ConcurrentProcessor;
import service.PriorityCalculator;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrentProcessorTest {

    @Test
    void testParallelPriorityCalculationWith50Incidents() {

        List<RescueIncident> incidents = new ArrayList<>();


        Reporter reporter = new Reporter(
                "R001",
                "Test Reporter",
                "0771234567",
                "test@example.com",
                "Wildlife Volunteer"
        );

        String[] conditions = {
                "critical", "severely injured", "injured",
                "trapped", "displaced", "abandoned"
        };

        String[] risks = {"high", "medium", "low"};

        for (int i = 1; i <= 50; i++) {

            Animal animal = new Animal(
                    "A" + i,
                    "dog",
                    conditions[(i - 1) % conditions.length],
                    ""
            );

            RescueIncident incident = new RescueIncident(
                    "INC" + i,
                    animal,
                    (i % 5) + 1,
                    "Test Location " + i,
                    i % 2 == 0,
                    risks[(i - 1) % risks.length],
                    reporter
            );

            incidents.add(incident);
        }

        // Calculate expected priorities sequentially.
        PriorityCalculator calculator = new PriorityCalculator();

        List<PriorityLevel> expectedPriorities = new ArrayList<>();

        for (RescueIncident incident : incidents) {
            expectedPriorities.add(
                    calculator.calculatePriority(incident)
            );
        }


        ConcurrentProcessor processor = new ConcurrentProcessor();

        processor.calculatePrioritiesConcurrently(incidents);

        // Verify all 50 priorities.
        assertEquals(50, incidents.size());

        for (int i = 0; i < incidents.size(); i++) {

            assertNotNull(
                    incidents.get(i).getPriority(),
                    "Priority should not be null for incident " + i
            );

            assertEquals(
                    expectedPriorities.get(i),
                    incidents.get(i).getPriority(),
                    "Parallel and sequential priorities should match."
            );
        }
    }
}
