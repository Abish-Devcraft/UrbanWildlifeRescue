
package main;

import model.Animal;
import model.Reporter;
import model.RescueIncident;
import service.PriorityCalculator;

public class ModelTest {

    public static void main(String[] args) {

        Reporter reporter = new Reporter(
                "R001",
                "John Smith",
                "0771234567",
                "john@example.com",
                "Public"
        );

        Animal animal = new Animal(
                "A001",
                "Bird",
                "Critical",
                "First Aid"
        );

        RescueIncident incident = new RescueIncident(
                "INC001",
                animal,
                2,
                "Negombo",
                true,
                "High",
                reporter
        );

        PriorityCalculator calculator = new PriorityCalculator();

        calculator.updateIncidentPriority(incident);

        System.out.println("Incident ID: " + incident.getIncidentId());
        System.out.println("Animal: " + incident.getAnimal().getAnimalCategory());
        System.out.println("Priority Score: " + calculator.calculateScore(incident));
        System.out.println("Priority Level: " + incident.getPriority());

    }
}
