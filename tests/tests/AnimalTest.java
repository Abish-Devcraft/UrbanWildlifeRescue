
package tests;

import model.Animal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {

    @Test
    void testAnimalCreation() {

        Animal animal = new Animal(
                "A001",
                "Bird",
                "Critical",
                "First Aid"
        );

        assertEquals("A001", animal.getAnimalId());
        assertEquals("Bird", animal.getAnimalCategory());
        assertEquals("Critical", animal.getCondition());
        assertEquals("First Aid", animal.getSpecialRequirements());
    }

    @Test
    void testAnimalCreationWithEmptyRequirements() {

        Animal animal = new Animal(
                "A002",
                "Dog",
                "Injured",
                null
        );

        assertEquals("", animal.getSpecialRequirements());
    }

    @Test
    void testAnimalCreationWithEmptyId() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Animal("", "Bird", "Critical", "First Aid");
        });
    }

    @Test
    void testAnimalCreationWithEmptyCategory() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Animal("A003", "", "Critical", "First Aid");
        });
    }

    @Test
    void testAnimalCreationWithEmptyCondition() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Animal("A004", "Bird", "", "First Aid");
        });
    }

    @Test
    void testUpdateAnimalCategory() {

        Animal animal = new Animal(
                "A005", "Bird", "Healthy", ""
        );

        animal.setAnimalCategory("Eagle");

        assertEquals("Eagle", animal.getAnimalCategory());
    }

    @Test
    void testUpdateAnimalCondition() {

        Animal animal = new Animal(
                "A006", "Dog", "Injured", ""
        );

        animal.setCondition("Critical");

        assertEquals("Critical", animal.getCondition());
    }

    @Test
    void testUpdateAnimalWithInvalidCondition() {

        Animal animal = new Animal(
                "A007", "Cat", "Healthy", ""
        );

        assertThrows(IllegalArgumentException.class, () -> {
            animal.setCondition("");
        });
    }
}
