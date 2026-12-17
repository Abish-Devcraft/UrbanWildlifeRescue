
package tests;

import file.PersonFileManager;
import model.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PersonFileManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadAllPersonTypes() throws Exception {

        PersonFileManager manager = new PersonFileManager();

        List<Person> people = new ArrayList<>();

        Reporter reporter = new Reporter(
                "R001", "John Smith",
                "0771234567", "john@example.com", "Public"
        );
        reporter.setUsername("john");
        reporter.setPassword("report123");

        RescueOfficer officer = new RescueOfficer(
                "O001", "David",
                "0711234567", "david@example.com", "Field Officer"
        );
        officer.setUsername("david");
        officer.setPassword("officer123");

        RescueCoordinator coordinator = new RescueCoordinator(
                "C001", "Admin",
                "0751234567", "admin@example.com"
        );
        coordinator.setUsername("admin");
        coordinator.setPassword("admin123");

        people.add(reporter);
        people.add(officer);
        people.add(coordinator);

        Path file = tempDir.resolve("people.csv");

        manager.savePeople(people, file);

        List<Person> loaded = manager.loadPeople(file);

        assertEquals(3, loaded.size());

        assertInstanceOf(Reporter.class, loaded.get(0));
        assertInstanceOf(RescueOfficer.class, loaded.get(1));
        assertInstanceOf(RescueCoordinator.class, loaded.get(2));

        assertEquals("john", loaded.get(0).getUsername());
        assertEquals("david", loaded.get(1).getUsername());
        assertEquals("admin", loaded.get(2).getUsername());

        assertTrue(loaded.get(0).verifyPassword("report123"));
        assertTrue(loaded.get(1).verifyPassword("officer123"));
        assertTrue(loaded.get(2).verifyPassword("admin123"));

        assertEquals("Public",
                ((Reporter) loaded.get(0)).getReporterType());

        assertEquals("Field Officer",
                ((RescueOfficer) loaded.get(1)).getPosition());
    }

    @Test
    void testPasswordIsNotSavedAsPlainText() throws Exception {

        PersonFileManager manager = new PersonFileManager();

        Reporter reporter = new Reporter(
                "R001", "John",
                "0771234567", "john@example.com", "Public"
        );

        reporter.setUsername("john");
        reporter.setPassword("secret123");

        Path file = tempDir.resolve("people.csv");

        manager.savePeople(List.of(reporter), file);

        String csv = java.nio.file.Files.readString(file);

        assertFalse(csv.contains("secret123"));
        assertTrue(csv.contains("PBKDF2$"));
    }

    @Test
    void testEmptyPeopleList() throws Exception {

        PersonFileManager manager = new PersonFileManager();

        Path file = tempDir.resolve("empty.csv");

        manager.savePeople(new ArrayList<>(), file);

        List<Person> loaded = manager.loadPeople(file);

        assertTrue(loaded.isEmpty());
    }


    @Test
    void testLoadPeopleRejectsIncorrectHeaders() throws IOException {

        Path file = tempDir.resolve("wrong-people-headers.csv");

        Files.writeString(
                file,
                "id,name,contact,email,role\n" +
                        "R001,John,0771234567,john@example.com,Reporter\n"
        );

        PersonFileManager manager = new PersonFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadPeople(file)
        );
    }

    @Test
    void testLoadPeopleRejectsMissingColumns() throws IOException {

        Path file = tempDir.resolve("missing-people-columns.csv");

        Files.writeString(
                file,
                "personId,name,contactNumber,email,role,username,passwordHash,reporterType,position\n" +
                        "R001,John,0771234567,john@example.com,Reporter,user1,hash,Public\n"
        );

        PersonFileManager manager = new PersonFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadPeople(file)
        );
    }

    @Test
    void testLoadPeopleRejectsDuplicateIDs() throws IOException {

        Path file = tempDir.resolve("duplicate-people.csv");

        Files.writeString(
                file,
                "personId,name,contactNumber,email,role,username,passwordHash,reporterType,position\n" +
                        "R001,John,0771234567,john@example.com,Reporter,user1,hash,Public,\n" +
                        "R001,David,0771234568,david@example.com,Reporter,user2,hash,Public,\n"
        );

        PersonFileManager manager = new PersonFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadPeople(file)
        );
    }

    @Test
    void testLoadPeopleRejectsUnknownRole() throws IOException {

        Path file = tempDir.resolve("unknown-role.csv");

        Files.writeString(
                file,
                "personId,name,contactNumber,email,role,username,passwordHash,reporterType,position\n" +
                        "X001,Unknown,0771234567,unknown@example.com,Administrator,user1,hash,,\n"
        );

        PersonFileManager manager = new PersonFileManager();

        assertThrows(
                IOException.class,
                () -> manager.loadPeople(file)
        );
    }

}
