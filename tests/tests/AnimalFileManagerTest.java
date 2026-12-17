
package tests;

import file.AnimalFileManager;
import model.Animal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AnimalFileManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadAnimals() throws Exception {

        AnimalFileManager manager = new AnimalFileManager();

        List<Animal> animals = List.of(
                new Animal("A001", "Dog", "Injured", "First aid"),
                new Animal("A002", "Cat", "Trapped", "Rescue cage")
        );

        Path file = tempDir.resolve("animals.csv");

        manager.saveAnimals(animals, file);

        List<Animal> loaded = manager.loadAnimals(file);

        assertEquals(2, loaded.size());
        assertEquals("A001", loaded.get(0).getAnimalId());
        assertEquals("Dog", loaded.get(0).getAnimalCategory());
        assertEquals("Injured", loaded.get(0).getCondition());
        assertEquals("First aid",
                loaded.get(0).getSpecialRequirements());

        assertEquals("A002", loaded.get(1).getAnimalId());
    }

    @Test
    void testEmptyAnimalList() throws Exception {

        AnimalFileManager manager = new AnimalFileManager();

        Path file = tempDir.resolve("animals.csv");

        manager.saveAnimals(List.of(), file);

        assertTrue(manager.loadAnimals(file).isEmpty());
    }

    @Test
    void testDuplicateAnimalIdsRejected() {

        AnimalFileManager manager = new AnimalFileManager();

        List<Animal> animals = List.of(
                new Animal("A001", "Dog", "Injured", ""),
                new Animal("a001", "Cat", "Trapped", "")
        );

        Path file = tempDir.resolve("animals.csv");

        assertThrows(IllegalArgumentException.class,
                () -> manager.saveAnimals(animals, file));
    }

    @Test
    void testInvalidAnimalRowRejected() throws Exception {

        Path file = tempDir.resolve("animals.csv");

        java.nio.file.Files.writeString(file,
                "\"animalId\",\"animalCategory\",\"condition\",\"specialRequirements\"\n"
                        + "\"A001\",\"Dog\",\"Injured\"\n");

        AnimalFileManager manager = new AnimalFileManager();

        assertThrows(java.io.IOException.class,
                () -> manager.loadAnimals(file));
    }


    @Test
    void testLoadAnimalsRejectsIncorrectHeaders() throws IOException {

        Path file = tempDir.resolve("wrong-headers.csv");

        Files.writeString(
                file,
                "id,category,condition,requirements\n" +
                        "A001,Bird,Critical,First Aid\n"
        );

        AnimalFileManager manager = new AnimalFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadAnimals(file)
        );
    }

    @Test
    void testLoadAnimalsRejectsMissingColumns() throws IOException {

        Path file = tempDir.resolve("missing-columns.csv");

        Files.writeString(
                file,
                "animalId,animalCategory,condition,specialRequirements\n" +
                        "A001,Bird,Critical\n"
        );

        AnimalFileManager manager = new AnimalFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadAnimals(file)
        );
    }

    @Test
    void testLoadAnimalsRejectsDuplicateIDs() throws IOException {

        Path file = tempDir.resolve("duplicate-animals.csv");

        Files.writeString(
                file,
                "animalId,animalCategory,condition,specialRequirements\n" +
                        "A001,Bird,Critical,First Aid\n" +
                        "A001,Cat,Injured,Medicine\n"
        );

        AnimalFileManager manager = new AnimalFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadAnimals(file)
        );
    }

    @Test
    void testLoadAnimalsRejectsEmptyAnimalID() throws IOException {

        Path file = tempDir.resolve("empty-animal-id.csv");

        Files.writeString(
                file,
                "animalId,animalCategory,condition,specialRequirements\n" +
                        ",Bird,Critical,First Aid\n"
        );

        AnimalFileManager manager = new AnimalFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadAnimals(file)
        );
    }

}
