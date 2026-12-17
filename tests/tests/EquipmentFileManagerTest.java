
package tests;

import file.EquipmentFileManager;
import model.Equipment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class EquipmentFileManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadEquipment() throws Exception {

        EquipmentFileManager manager = new EquipmentFileManager();

        List<Equipment> equipment = List.of(
                new Equipment("E001", "Rescue Cage",
                        "Rescue", "Good", true),
                new Equipment("E002", "First Aid Kit",
                        "Medical", "Good", false)
        );

        Path file = tempDir.resolve("equipment.csv");

        manager.saveEquipment(equipment, file);

        List<Equipment> loaded = manager.loadEquipment(file);

        assertEquals(2, loaded.size());

        assertEquals("E001", loaded.get(0).getEquipmentId());
        assertEquals("Rescue Cage",
                loaded.get(0).getEquipmentName());
        assertEquals("Rescue",
                loaded.get(0).getEquipmentCategory());
        assertEquals("Good", loaded.get(0).getCondition());
        assertTrue(loaded.get(0).isAvailable());

        assertEquals("E002", loaded.get(1).getEquipmentId());
        assertFalse(loaded.get(1).isAvailable());
    }

    @Test
    void testEmptyEquipmentList() throws Exception {

        EquipmentFileManager manager = new EquipmentFileManager();

        Path file = tempDir.resolve("equipment.csv");

        manager.saveEquipment(List.of(), file);

        assertTrue(manager.loadEquipment(file).isEmpty());
    }

    @Test
    void testDuplicateEquipmentIdsRejected() {

        EquipmentFileManager manager = new EquipmentFileManager();

        List<Equipment> equipment = List.of(
                new Equipment("E001", "Cage",
                        "Rescue", "Good", true),
                new Equipment("e001", "Kit",
                        "Medical", "Good", true)
        );

        Path file = tempDir.resolve("equipment.csv");

        assertThrows(IllegalArgumentException.class,
                () -> manager.saveEquipment(equipment, file));
    }

    @Test
    void testInvalidAvailabilityRejected() throws Exception {

        Path file = tempDir.resolve("equipment.csv");

        Files.writeString(file,
                "\"equipmentId\",\"equipmentName\","
                        + "\"equipmentCategory\",\"condition\","
                        + "\"available\"\n"
                        + "\"E001\",\"Cage\",\"Rescue\","
                        + "\"Good\",\"maybe\"\n");

        EquipmentFileManager manager = new EquipmentFileManager();

        assertThrows(java.io.IOException.class,
                () -> manager.loadEquipment(file));
    }


    @Test
    void testLoadEquipmentRejectsIncorrectHeaders() throws IOException {

        Path file = tempDir.resolve("wrong-equipment-headers.csv");

        Files.writeString(
                file,
                "id,name,category,condition,available\n" +
                        "E001,First Aid Kit,Medical,Good,true\n"
        );

        EquipmentFileManager manager = new EquipmentFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadEquipment(file)
        );
    }

    @Test
    void testLoadEquipmentRejectsMissingColumns() throws IOException {

        Path file = tempDir.resolve("missing-equipment-columns.csv");

        Files.writeString(
                file,
                "equipmentId,equipmentName,equipmentCategory,condition,available\n" +
                        "E001,First Aid Kit,Medical,Good\n"
        );

        EquipmentFileManager manager = new EquipmentFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadEquipment(file)
        );
    }

    @Test
    void testLoadEquipmentRejectsDuplicateIDs() throws IOException {

        Path file = tempDir.resolve("duplicate-equipment.csv");

        Files.writeString(
                file,
                "equipmentId,equipmentName,equipmentCategory,condition,available\n" +
                        "E001,First Aid Kit,Medical,Good,true\n" +
                        "E001,Rescue Kit,Medical,Good,false\n"
        );

        EquipmentFileManager manager = new EquipmentFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadEquipment(file)
        );
    }

    @Test
    void testLoadEquipmentRejectsInvalidAvailability() throws IOException {

        Path file = tempDir.resolve("invalid-availability.csv");

        Files.writeString(
                file,
                "equipmentId,equipmentName,equipmentCategory,condition,available\n" +
                        "E001,First Aid Kit,Medical,Good,yes\n"
        );

        EquipmentFileManager manager = new EquipmentFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadEquipment(file)
        );
    }

}
