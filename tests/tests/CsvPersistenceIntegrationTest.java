
package tests;

import file.AnimalFileManager;
import file.EquipmentFileManager;
import file.IncidentFileManager;
import file.PersonFileManager;
import file.TeamFileManager;

import model.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvPersistenceIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void testAllFiveCsvFilesSaveAndLoadSuccessfully()
            throws IOException {

        // FILE PATHS
        Path animalPath = tempDir.resolve("animals.csv");
        Path equipmentPath = tempDir.resolve("equipment.csv");
        Path peoplePath = tempDir.resolve("people.csv");
        Path teamPath = tempDir.resolve("teams.csv");
        Path incidentPath = tempDir.resolve("incidents.csv");

        // FILE MANAGERS
        AnimalFileManager animalManager =
                new AnimalFileManager();

        EquipmentFileManager equipmentManager =
                new EquipmentFileManager();

        PersonFileManager personManager =
                new PersonFileManager();

        TeamFileManager teamManager =
                new TeamFileManager();

        IncidentFileManager incidentManager =
                new IncidentFileManager();

        // STEP 1: CREATE ANIMAL
        Animal animal = new Animal(
                "A001",
                "Bird",
                "Critical",
                "First Aid"
        );

        // STEP 2: CREATE EQUIPMENT
        Equipment equipment = new Equipment(
                "E001",
                "First Aid Kit",
                "Medical",
                "Good",
                true
        );

        // STEP 3: CREATE PEOPLE
        Reporter reporter = new Reporter(
                "R001",
                "Jane Smith",
                "0771234567",
                "jane@example.com",
                "Public"
        );

        RescueOfficer officer = new RescueOfficer(
                "O001",
                "David Silva",
                "0771234568",
                "david@example.com",
                "Senior Officer"
        );

        List<Person> people = new ArrayList<>();
        people.add(reporter);
        people.add(officer);

        // STEP 4: CREATE RESCUE TEAM
        RescueTeam team = new RescueTeam(
                "T001",
                "Bird Rescue Team",
                new ArrayList<>(List.of(officer)),
                List.of("Bird"),
                List.of("First Aid"),
                new ArrayList<>(List.of(equipment)),
                TeamStatus.AVAILABLE,
                3
        );

        // STEP 5: CREATE INCIDENT
        RescueIncident incident = new RescueIncident(
                "INC001",
                animal,
                3,
                "Negombo",
                true,
                "High",
                reporter
        );

        incident.setPriority(PriorityLevel.HIGH);

        // STEP 6: SAVE ALL FIVE CSV FILES
        animalManager.saveAnimals(
                List.of(animal),
                animalPath
        );

        equipmentManager.saveEquipment(
                List.of(equipment),
                equipmentPath
        );

        personManager.savePeople(
                people,
                peoplePath
        );

        teamManager.saveTeamsWithEquipmentReferences(
                List.of(team),
                teamPath
        );

        incidentManager.saveIncidentsWithReferences(
                List.of(incident),
                incidentPath
        );

        // VERIFY THAT ALL FILES WERE CREATED
        assertTrue(java.nio.file.Files.exists(animalPath));
        assertTrue(java.nio.file.Files.exists(equipmentPath));
        assertTrue(java.nio.file.Files.exists(peoplePath));
        assertTrue(java.nio.file.Files.exists(teamPath));
        assertTrue(java.nio.file.Files.exists(incidentPath));

        // STEP 7: LOAD MASTER RECORDS FIRST
        List<Animal> loadedAnimals =
                animalManager.loadAnimals(animalPath);

        List<Equipment> loadedEquipment =
                equipmentManager.loadEquipment(equipmentPath);

        List<Person> loadedPeople =
                personManager.loadPeople(peoplePath);

        // STEP 8: GET REPORTERS FROM PEOPLE
        List<Reporter> loadedReporters = new ArrayList<>();

        for (Person person : loadedPeople) {
            if (person instanceof Reporter loadedReporter) {
                loadedReporters.add(loadedReporter);
            }
        }

        // STEP 9: LOAD TEAMS USING EQUIPMENT REFERENCES
        List<RescueTeam> loadedTeams =
                teamManager.loadTeams(
                        teamPath,
                        loadedEquipment
                );

        // STEP 10: LOAD INCIDENTS USING ALL REFERENCES
        List<RescueIncident> loadedIncidents =
                incidentManager.loadIncidents(
                        incidentPath,
                        loadedAnimals,
                        loadedReporters,
                        loadedTeams
                );

        // STEP 11: VERIFY ALL RECORDS
        assertEquals(1, loadedAnimals.size());
        assertEquals(1, loadedEquipment.size());
        assertEquals(2, loadedPeople.size());
        assertEquals(1, loadedTeams.size());
        assertEquals(1, loadedIncidents.size());

        // VERIFY ANIMAL
        assertEquals(
                "A001",
                loadedAnimals.get(0).getAnimalId()
        );

        // VERIFY EQUIPMENT
        assertEquals(
                "E001",
                loadedEquipment.get(0).getEquipmentId()
        );

        // VERIFY PEOPLE
        assertEquals(
                "Jane Smith",
                loadedReporters.get(0).getName()
        );

        // VERIFY TEAM
        RescueTeam loadedTeam = loadedTeams.get(0);

        assertEquals("T001", loadedTeam.getTeamId());
        assertEquals(1, loadedTeam.getMembers().size());
        assertEquals(1, loadedTeam.getEquipment().size());

        // VERIFY INCIDENT
        RescueIncident loadedIncident =
                loadedIncidents.get(0);

        assertEquals("INC001", loadedIncident.getIncidentId());
        assertEquals("Negombo", loadedIncident.getLocation());

        // VERIFY RELATIONSHIPS
        assertSame(
                loadedAnimals.get(0),
                loadedIncident.getAnimal()
        );

        assertSame(
                loadedReporters.get(0),
                loadedIncident.getReporter()
        );

        assertSame(
                loadedEquipment.get(0),
                loadedTeam.getEquipment().get(0)
        );
    }
}
