
package main;

import file.AnimalFileManager;
import file.EquipmentFileManager;
import file.IncidentFileManager;
import file.PersonFileManager;
import file.TeamFileManager;

import model.*;
import service.IncidentManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MainMenu {

    private final Scanner scanner = new Scanner(System.in);

    private IncidentManager manager = new IncidentManager();

    private final List<Person> people = new ArrayList<>();
    private final List<Animal> animals = new ArrayList<>();
    private final List<Equipment> equipment = new ArrayList<>();

    private final AnimalFileManager animalFileManager =
            new AnimalFileManager();

    private final EquipmentFileManager equipmentFileManager =
            new EquipmentFileManager();

    private final PersonFileManager personFileManager =
            new PersonFileManager();

    private final TeamFileManager teamFileManager =
            new TeamFileManager();

    private final IncidentFileManager incidentFileManager =
            new IncidentFileManager();

    private final Path dataDirectory = Path.of("data");

    private final Path animalsPath = dataDirectory.resolve("animals.csv");
    private final Path equipmentPath = dataDirectory.resolve("equipment.csv");
    private final Path peoplePath = dataDirectory.resolve("people.csv");
    private final Path teamsPath = dataDirectory.resolve("teams.csv");
    private final Path incidentsPath = dataDirectory.resolve("incidents.csv");

    private boolean persistenceReady = true;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public MainMenu() {
        initializeData();
    }

    // =====================================================
    // INITIALIZATION
    // =====================================================

    private void initializeData() {

        try {
            Files.createDirectories(dataDirectory);

            System.out.println("\n--- SYSTEM INITIALIZATION ---");
            System.out.println("Data directory: " + dataDirectory.toAbsolutePath());

            // Missing or zero-byte files are treated as empty datasets.
            people.clear();
            if (Files.exists(peoplePath) && Files.size(peoplePath) > 0) {
                people.addAll(personFileManager.loadPeople(peoplePath));
            }
            ensureDefaultCoordinator();
            System.out.println("People loaded: " + people.size());

            animals.clear();
            if (Files.exists(animalsPath) && Files.size(animalsPath) > 0) {
                animals.addAll(animalFileManager.loadAnimals(animalsPath));
            }
            System.out.println("Animals loaded: " + animals.size());

            equipment.clear();
            if (Files.exists(equipmentPath) && Files.size(equipmentPath) > 0) {
                equipment.addAll(equipmentFileManager.loadEquipment(equipmentPath));
            }
            System.out.println("Equipment loaded: " + equipment.size());

            List<RescueTeam> loadedTeams = new ArrayList<>();
            if (Files.exists(teamsPath) && Files.size(teamsPath) > 0) {
                loadedTeams.addAll(loadTeamsAutomatically(teamsPath, equipment, people));
            }
            mergeTeamOfficersIntoPeople(loadedTeams);
            System.out.println("Teams loaded: " + loadedTeams.size());

            List<RescueIncident> loadedIncidents = new ArrayList<>();
            if (Files.exists(incidentsPath) && Files.size(incidentsPath) > 0) {
                loadedIncidents.addAll(loadIncidentsAutomatically(
                        incidentsPath, animals, people, loadedTeams));
                mergeIncidentRecordsIntoMasters(loadedIncidents);
            }
            System.out.println("Incidents loaded: " + loadedIncidents.size());

            manager = new IncidentManager();
            for (RescueTeam team : loadedTeams) {
                manager.addTeam(team);
            }
            for (RescueIncident incident : loadedIncidents) {
                manager.addIncident(incident);
            }

            persistenceReady = true;
            // Writes headers for any missing files and persists the default coordinator.
            saveAllData();

            System.out.println("\nSystem initialization completed.");
            System.out.println("Accounts loaded: " + people.size());

        } catch (IOException | RuntimeException e) {
            // The application remains usable in memory even if a file is malformed.
            persistenceReady = false;
            System.out.println("Data initialization warning: " + e.getMessage());
            System.out.println("The application will continue with the data loaded so far.");
        }
    }

    // =====================================================
    // DEFAULT COORDINATOR
    // =====================================================

    private void createDefaultCoordinator(String id) {

        RescueCoordinator admin = new RescueCoordinator(
                id,
                "System Administrator",
                "0770000000",
                "admin@rescue.local"
        );

        admin.setUsername("admin");
        admin.setPassword("admin123");

        people.add(admin);

        System.out.println("Default coordinator account created.");
    }

    private void ensureDefaultCoordinator() {

        // A coordinator may have changed the default username. Preserve any
        // existing coordinator account and its credentials across restarts.
        for (Person person : people) {
            if (person instanceof RescueCoordinator) {
                System.out.println("Existing coordinator account found.");
                return;
            }
        }

        String adminId = "C001";
        int counter = 1;
        while (personIdExists(adminId)) {
            counter++;
            adminId = String.format("C%03d", counter);
        }
        createDefaultCoordinator(adminId);
    }

    // =====================================================
    // LOAD DATA FROM DIRECTORY
    // =====================================================

    private void loadDataFromDirectory(Path directory)
            throws IOException {

        if (!Files.isDirectory(directory)) {
            throw new IOException("Import path is not a directory: " + directory);
        }

        Path animalFile = directory.resolve("animals.csv");
        Path equipmentFile = directory.resolve("equipment.csv");
        Path peopleFile = directory.resolve("people.csv");
        Path teamFile = directory.resolve("teams.csv");
        Path incidentFile = directory.resolve("incidents.csv");

        // An omitted file leaves the current dataset unchanged. A present but
        // zero-byte file deliberately imports an empty dataset.
        List<Person> loadedPeople = Files.exists(peopleFile)
                ? (Files.size(peopleFile) == 0 ? new ArrayList<>() : personFileManager.loadPeople(peopleFile))
                : new ArrayList<>(people);
        List<Animal> loadedAnimals = Files.exists(animalFile)
                ? (Files.size(animalFile) == 0 ? new ArrayList<>() : animalFileManager.loadAnimals(animalFile))
                : new ArrayList<>(animals);
        List<Equipment> loadedEquipment = Files.exists(equipmentFile)
                ? (Files.size(equipmentFile) == 0 ? new ArrayList<>() : equipmentFileManager.loadEquipment(equipmentFile))
                : new ArrayList<>(equipment);

        List<RescueTeam> loadedTeams;
        if (Files.exists(teamFile)) {
            loadedTeams = Files.size(teamFile) == 0
                    ? new ArrayList<>()
                    : loadTeamsAutomatically(teamFile, loadedEquipment, loadedPeople);
        } else {
            loadedTeams = new ArrayList<>(manager.getAllTeams());
        }
        mergeOfficers(loadedPeople, loadedTeams);

        List<RescueIncident> loadedIncidents;
        if (Files.exists(incidentFile)) {
            loadedIncidents = Files.size(incidentFile) == 0
                    ? new ArrayList<>()
                    : loadIncidentsAutomatically(incidentFile, loadedAnimals, loadedPeople, loadedTeams);
        } else {
            loadedIncidents = new ArrayList<>(manager.getAllIncidents());
        }
        mergeIncidentRecordsIntoMasters(loadedIncidents, loadedAnimals, loadedPeople);

        people.clear();
        people.addAll(loadedPeople);
        animals.clear();
        animals.addAll(loadedAnimals);
        equipment.clear();
        equipment.addAll(loadedEquipment);

        manager = new IncidentManager();
        for (RescueTeam team : loadedTeams) {
            manager.addTeam(team);
        }
        for (RescueIncident incident : loadedIncidents) {
            manager.addIncident(incident);
        }

        ensureDefaultCoordinator();
    }

    /** Loads either the original embedded-record CSV or the newer reference CSV. */
    private List<RescueTeam> loadTeamsAutomatically(Path file) throws IOException {
        return loadTeamsAutomatically(file, equipment, people);
    }

    private List<RescueTeam> loadTeamsAutomatically(
            Path file,
            List<Equipment> availableEquipment,
            List<? extends Person> availablePeople
    ) throws IOException {
        if (!Files.exists(file) || Files.size(file) == 0) {
            return new ArrayList<>();
        }
        String csv = Files.readString(file);
        if (csv.isBlank()) {
            return new ArrayList<>();
        }
        if (csv.contains("~")) {
            return teamFileManager.loadTeams(file);
        }
        return teamFileManager.loadTeamsWithReferences(
                file, availableEquipment, availablePeople);
    }

    private void mergeTeamOfficersIntoPeople(List<RescueTeam> teams) {
        mergeOfficers(people, teams);
    }

    private List<RescueIncident> loadIncidentsAutomatically(
            Path file,
            List<Animal> availableAnimals,
            List<Person> availablePeople,
            List<RescueTeam> availableTeams
    ) throws IOException {
        if (!Files.exists(file) || Files.size(file) == 0) {
            return new ArrayList<>();
        }
        String firstLine;
        try (var reader = Files.newBufferedReader(file)) {
            firstLine = reader.readLine();
        }
        if (firstLine == null || firstLine.isBlank()) {
            return new ArrayList<>();
        }
        if (firstLine.startsWith("\uFEFF")) {
            firstLine = firstLine.substring(1);
        }
        if (firstLine.contains("animalCategory")) {
            return incidentFileManager.loadIncidents(file, availableTeams);
        }
        return incidentFileManager.loadIncidents(
                file, availableAnimals, availablePeople, availableTeams);
    }

    private void mergeIncidentRecordsIntoMasters(List<RescueIncident> incidents) {
        mergeIncidentRecordsIntoMasters(incidents, animals, people);
    }

    private void mergeIncidentRecordsIntoMasters(
            List<RescueIncident> incidents,
            List<Animal> targetAnimals,
            List<Person> targetPeople
    ) {
        for (RescueIncident incident : incidents) {
            Animal incidentAnimal = incident.getAnimal();
            boolean animalExists = targetAnimals.stream().anyMatch(animal ->
                    animal.getAnimalId().equalsIgnoreCase(incidentAnimal.getAnimalId()));
            if (!animalExists) {
                targetAnimals.add(incidentAnimal);
            }

            Person reporter = incident.getReportedBy();
            boolean personExists = targetPeople.stream().anyMatch(person ->
                    person.getPersonId().equalsIgnoreCase(reporter.getPersonId()));
            if (!personExists) {
                targetPeople.add(reporter);
            }
        }
    }

    private void mergeOfficers(List<Person> targetPeople, List<RescueTeam> teams) {
        for (RescueTeam team : teams) {
            for (RescueOfficer officer : team.getMembers()) {
                boolean exists = targetPeople.stream().anyMatch(person ->
                        person.getPersonId().equalsIgnoreCase(officer.getPersonId()));
                if (!exists) {
                    targetPeople.add(officer);
                }
            }
        }
    }

    // =====================================================
    // SAVE ALL DATA
    // =====================================================

    private void saveAllData() {

        if (!persistenceReady) {
            System.out.println(
                    "Cannot save because CSV persistence is unavailable."
            );
            return;
        }

        try {

            Files.createDirectories(dataDirectory);

            List<Animal> allAnimals = collectAnimals();
            List<Equipment> allEquipment = collectEquipment();

            animalFileManager.saveAnimals(
                    allAnimals,
                    animalsPath
            );

            equipmentFileManager.saveEquipment(
                    allEquipment,
                    equipmentPath
            );

            personFileManager.savePeople(
                    people,
                    peoplePath
            );

            teamFileManager.saveTeamsWithReferences(
                    manager.getAllTeams(),
                    teamsPath
            );

            incidentFileManager.saveIncidentsWithReferences(
                    manager.getAllIncidents(),
                    incidentsPath
            );

            animals.clear();
            animals.addAll(allAnimals);

            equipment.clear();
            equipment.addAll(allEquipment);

            System.out.println("All CSV files saved successfully.");

        } catch (IOException | RuntimeException e) {

            System.out.println(
                    "CSV saving failed: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    private List<Animal> collectAnimals() {

        Map<String, Animal> uniqueAnimals =
                new LinkedHashMap<>();

        for (Animal animal : animals) {

            uniqueAnimals.put(
                    animal.getAnimalId().toLowerCase(),
                    animal
            );
        }

        for (RescueIncident incident : manager.getAllIncidents()) {

            Animal animal = incident.getAnimal();

            uniqueAnimals.put(
                    animal.getAnimalId().toLowerCase(),
                    animal
            );
        }

        return new ArrayList<>(uniqueAnimals.values());
    }

    private List<Equipment> collectEquipment() {

        Map<String, Equipment> uniqueEquipment =
                new LinkedHashMap<>();

        for (Equipment item : equipment) {

            uniqueEquipment.put(
                    item.getEquipmentId().toLowerCase(),
                    item
            );
        }

        for (RescueTeam team : manager.getAllTeams()) {

            for (Equipment item : team.getEquipment()) {

                uniqueEquipment.put(
                        item.getEquipmentId().toLowerCase(),
                        item
                );
            }
        }

        return new ArrayList<>(uniqueEquipment.values());
    }

    // =====================================================
    // MAIN MENU
    // =====================================================

    public void start() {

        boolean running = true;

        while (running) {

            System.out.println("\n======================================");
            System.out.println("       URBAN WILDLIFE RESCUE SYSTEM");
            System.out.println("======================================");

            System.out.println("1. Login");
            System.out.println("2. Register as Reporter");
            System.out.println("3. Exit");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> login();

                case 2 -> registerReporter();

                case 3 -> {
                    running = false;
                    System.out.println(
                            "Thank you for using the system!"
                    );
                }

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // =====================================================
    // LOGIN
    // =====================================================

    private void login() {

        System.out.println("\n--- LOGIN ---");

        String username = readText("Username: ");
        String password = readText("Password: ");

        System.out.println("\nAccounts loaded: " + people.size());

        for (Person person : people) {

            if (person.getUsername() != null
                    && person.getUsername().equalsIgnoreCase(username)
                    && person.verifyPassword(password)) {

                System.out.println("\nLogin successful!");
                System.out.println("Welcome, " + person.getName());

                if (person instanceof RescueCoordinator coordinator) {

                    coordinatorMenu(coordinator);

                } else if (person instanceof Reporter reporter) {

                    reporterMenu(reporter);

                } else if (person instanceof RescueOfficer officer) {

                    officerMenu(officer);
                }

                return;
            }
        }

        System.out.println("Invalid username or password.");
    }

    // =====================================================
    // REPORTER REGISTRATION
    // =====================================================


    private void registerReporter() {

        System.out.println("\n--- REPORTER REGISTRATION ---");

        String id;
        String name;
        String contact;
        String email;
        String type;
        String username;
        String password;

        // Validate ID
        while (true) {
            id = readText("Reporter ID: ");

            if (id.isBlank()) {
                System.out.println("Reporter ID cannot be empty.");
            } else if (personIdExists(id)) {
                System.out.println("Person ID already exists.");
            } else {
                break;
            }
        }

        // Validate name
        while (true) {
            name = readText("Name: ");
            if (!name.isBlank()) break;
            System.out.println("Name cannot be empty.");
        }

        // Validate contact
        while (true) {
            contact = readText("Contact number: ");

            if (contact.matches("\\d{10,15}")) {
                break;
            }

            System.out.println("Enter a valid contact number (10-15 digits).");
        }

        // Validate email separately
        while (true) {
            email = readText("Email: ");

            try {
                new Reporter(id, name, contact, email, "Temporary");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid email: " + e.getMessage());
            }
        }

        // Validate reporter type
        while (true) {
            type = readText("Reporter type: ");

            if (!type.isBlank()) break;

            System.out.println("Reporter type cannot be empty.");
        }

        // Validate username
        while (true) {
            username = readText("Choose username: ");

            if (username.isBlank()) {
                System.out.println("Username cannot be empty.");
            } else if (usernameExists(username)) {
                System.out.println("Username already exists.");
            } else {
                break;
            }
        }

        // Validate password
        while (true) {
            password = readText("Choose password: ");

            if (password.length() < 6) {
                System.out.println("Password must contain at least 6 characters.");
            } else {
                break;
            }
        }

        try {
            Reporter reporter = new Reporter(
                    id, name, contact, email, type
            );

            reporter.setUsername(username);
            reporter.setPassword(password);

            people.add(reporter);

            saveAllData();

            System.out.println("\nReporter account created successfully!");

        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }



    private boolean usernameExists(String username) {

        for (Person person : people) {

            if (person.getUsername() != null
                    && person.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }

        return false;
    }

    private boolean personIdExists(String id) {

        for (Person person : people) {

            if (person.getPersonId().equalsIgnoreCase(id)) {
                return true;
            }
        }

        return false;
    }

    // =====================================================
    // COORDINATOR MENU
    // =====================================================

    private void coordinatorMenu(RescueCoordinator coordinator) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== COORDINATOR MENU =====");

            System.out.println("1. View All Incidents");
            System.out.println("2. Register Rescue Officer");
            System.out.println("3. Register Rescue Team");
            System.out.println("4. View All Rescue Teams");
            System.out.println("5. Find Suitable Rescue Teams");
            System.out.println("6. Assign Rescue Team");
            System.out.println("7. Update Incident Status");
            System.out.println("8. Report Rescue Incident");
            System.out.println("9. Import CSV Data");
            System.out.println("10. Manage Animals (CRUD)");
            System.out.println("11. Manage Equipment (CRUD)");
            System.out.println("12. Manage People (CRUD)");
            System.out.println("13. Manage Rescue Teams (CRUD)");
            System.out.println("14. Manage Incidents (CRUD)");
            System.out.println("15. Update My Profile");
            System.out.println("16. Logout");

            int choice = readInt("Enter choice: ");

            try {

                switch (choice) {

                    case 1 -> viewIncidents();
                    case 2 -> registerOfficer();
                    case 3 -> registerTeam();
                    case 4 -> viewTeams();
                    case 5 -> findSuitableTeams();
                    case 6 -> assignTeam();
                    case 7 -> updateStatus();
                    case 8 -> registerIncident(coordinator);
                    case 9 -> importCsvData();
                    case 10 -> manageAnimals();
                    case 11 -> manageEquipment();
                    case 12 -> managePeople();
                    case 13 -> manageTeams();
                    case 14 -> manageIncidents();
                    case 15 -> updateCoordinatorProfile(coordinator);
                    case 16 -> running = false;

                    default -> System.out.println("Invalid choice.");
                }

            } catch (RuntimeException e) {

                System.out.println(
                        "Operation failed: " + e.getMessage()
                );
            }
        }
    }

    private void updateCoordinatorProfile(RescueCoordinator coordinator) {

        System.out.println("\n--- UPDATE MY COORDINATOR PROFILE ---");
        String name = readText("Name: ");
        String contact = readText("Contact number: ");
        String email = readText("Email: ");
        String username = readText("Username: ");
        String newPassword = readText("New password (leave blank to keep current): ");

        if (!username.equalsIgnoreCase(coordinator.getUsername())
                && usernameExists(username)) {
            System.out.println("That username is already used by another account.");
            return;
        }

        try {
            // Validate all candidate values before modifying the logged-in account.
            RescueCoordinator candidate = new RescueCoordinator(
                    coordinator.getPersonId(), name, contact, email);
            candidate.setUsername(username);
            if (!newPassword.isBlank()) {
                candidate.setPassword(newPassword);
            }

            coordinator.setName(candidate.getName());
            coordinator.setContactNumber(candidate.getContactNumber());
            coordinator.setEmail(candidate.getEmail());
            coordinator.setUsername(candidate.getUsername());
            if (!newPassword.isBlank()) {
                coordinator.setPassword(newPassword);
            }

            saveAllData();
            System.out.println("Coordinator profile updated successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Profile was not updated: " + e.getMessage());
        }
    }

    // =====================================================
    // COORDINATOR CRUD MENUS
    // =====================================================

    private void manageAnimals() {
        boolean active = true;
        while (active) {
            System.out.println("\n--- ANIMAL MANAGEMENT ---");
            System.out.println("1. Create animal  2. View animals  3. Update animal  4. Delete animal  5. Back");
            switch (readInt("Choice: ")) {
                case 1 -> {
                    String id = readText("Animal ID: ");
                    if (animalExists(id)) { System.out.println("Animal ID already exists."); break; }
                    animals.add(new Animal(id, readText("Category: "),
                            readText("Condition: "), readText("Special requirements: ")));
                    saveAllData();
                    System.out.println("Animal created.");
                }
                case 2 -> {
                    if (animals.isEmpty()) System.out.println("No animal master records.");
                    for (Animal a : animals) printAnimal(a);
                }
                case 3 -> {
                    Animal a = findAnimal(readText("Animal ID: "));
                    if (a == null) { System.out.println("Animal not found."); break; }
                    a.setAnimalCategory(readText("New category: "));
                    a.setCondition(readText("New condition: "));
                    a.setSpecialRequirements(readText("New special requirements: "));
                    saveAllData();
                    System.out.println("Animal updated.");
                }
                case 4 -> {
                    String id = readText("Animal ID to delete: ");
                    if (isAnimalUsed(id)) { System.out.println("Cannot delete: this animal is linked to an incident."); break; }
                    boolean removed = animals.removeIf(a -> a.getAnimalId().equalsIgnoreCase(id));
                    if (removed) { saveAllData(); System.out.println("Animal deleted."); }
                    else System.out.println("Animal not found.");
                }
                case 5 -> active = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void printAnimal(Animal a) {
        System.out.println(a.getAnimalId() + " | " + a.getAnimalCategory()
                + " | " + a.getCondition() + " | " + a.getSpecialRequirements());
    }

    private Animal findAnimal(String id) {
        for (Animal a : collectAnimals()) if (a.getAnimalId().equalsIgnoreCase(id)) return a;
        return null;
    }

    private boolean isAnimalUsed(String id) {
        return manager.getAllIncidents().stream().anyMatch(i ->
                i.getAnimal().getAnimalId().equalsIgnoreCase(id));
    }

    private void manageEquipment() {
        boolean active = true;
        while (active) {
            System.out.println("\n--- EQUIPMENT MANAGEMENT ---");
            System.out.println("1. Create equipment  2. View equipment  3. Update equipment  4. Delete equipment  5. Back");
            switch (readInt("Choice: ")) {
                case 1 -> {
                    String id = readText("Equipment ID: ");
                    if (findEquipment(id) != null) { System.out.println("Equipment ID already exists."); break; }
                    equipment.add(new Equipment(id, readText("Name: "), readText("Category: "),
                            readText("Condition: "), readYesNo("Available? ")));
                    saveAllData();
                    System.out.println("Equipment created.");
                }
                case 2 -> {
                    List<Equipment> all = collectEquipment();
                    if (all.isEmpty()) System.out.println("No equipment records.");
                    for (Equipment e : all) printEquipment(e);
                }
                case 3 -> {
                    Equipment e = findEquipment(readText("Equipment ID: "));
                    if (e == null) { System.out.println("Equipment not found."); break; }
                    e.setEquipmentName(readText("New name: "));
                    e.setEquipmentCategory(readText("New category: "));
                    e.setCondition(readText("New condition: "));
                    e.setAvailable(readYesNo("Available? "));
                    saveAllData();
                    System.out.println("Equipment updated.");
                }
                case 4 -> {
                    String id = readText("Equipment ID to delete: ");
                    boolean used = manager.getAllTeams().stream().anyMatch(t ->
                            t.getEquipment().stream().anyMatch(e -> e.getEquipmentId().equalsIgnoreCase(id)));
                    if (used) { System.out.println("Cannot delete: equipment is assigned to a rescue team."); break; }
                    boolean removed = equipment.removeIf(e -> e.getEquipmentId().equalsIgnoreCase(id));
                    if (removed) { saveAllData(); System.out.println("Equipment deleted."); }
                    else System.out.println("Equipment not found.");
                }
                case 5 -> active = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private Equipment findEquipment(String id) {
        for (Equipment e : collectEquipment()) if (e.getEquipmentId().equalsIgnoreCase(id)) return e;
        return null;
    }

    private void printEquipment(Equipment e) {
        System.out.println(e.getEquipmentId() + " | " + e.getEquipmentName() + " | "
                + e.getEquipmentCategory() + " | " + e.getCondition() + " | available=" + e.isAvailable());
    }

    private void managePeople() {
        boolean active = true;
        while (active) {
            System.out.println("\n--- PEOPLE MANAGEMENT ---");
            System.out.println("1. View people  2. Update person  3. Delete person  4. Back");
            switch (readInt("Choice: ")) {
                case 1 -> {
                    for (Person p : people) System.out.println(p.getPersonId() + " | " + p.getName()
                            + " | " + p.getRole() + " | username=" + p.getUsername());
                }
                case 2 -> {
                    Person p = findPerson(readText("Person ID: "));
                    if (p == null) { System.out.println("Person not found."); break; }
                    p.setName(readText("New name: "));
                    p.setContactNumber(readText("New contact number: "));
                    p.setEmail(readText("New email: "));
                    String username = readText("New username (leave blank to keep current): ");
                    if (!username.isBlank() && !username.equalsIgnoreCase(p.getUsername())) {
                        if (usernameExists(username)) { System.out.println("Username already exists; username unchanged."); }
                        else p.setUsername(username);
                    }
                    if (p instanceof Reporter r) r.setReporterType(readText("Reporter type: "));
                    if (p instanceof RescueOfficer o) o.setPosition(readText("Officer position: "));
                    if (readYesNo("Change password? ")) p.setPassword(readText("New password: "));
                    saveAllData();
                    System.out.println("Person updated.");
                }
                case 3 -> {
                    String id = readText("Person ID to delete: ");
                    Person p = findPerson(id);
                    if (p == null) { System.out.println("Person not found."); break; }
                    if (p instanceof RescueCoordinator) { System.out.println("Coordinator account cannot be deleted here."); break; }
                    boolean reports = manager.getAllIncidents().stream().anyMatch(i -> i.getReportedBy().getPersonId().equalsIgnoreCase(id));
                    boolean member = manager.getAllTeams().stream().anyMatch(t -> t.getMembers().stream().anyMatch(o -> o.getPersonId().equalsIgnoreCase(id)));
                    if (reports || member) { System.out.println("Cannot delete: person is referenced by an incident or team."); break; }
                    people.remove(p);
                    saveAllData();
                    System.out.println("Person deleted.");
                }
                case 4 -> active = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private Person findPerson(String id) {
        for (Person p : people) if (p.getPersonId().equalsIgnoreCase(id)) return p;
        return null;
    }

    private void manageTeams() {
        boolean active = true;
        while (active) {
            System.out.println("\n--- RESCUE TEAM MANAGEMENT ---");
            System.out.println("1. View teams  2. Update team availability/capacity  3. Delete team  4. Back");
            switch (readInt("Choice: ")) {
                case 1 -> viewTeams();
                case 2 -> {
                    RescueTeam old = findTeam(readText("Team ID: "));
                    if (old == null) { System.out.println("Team not found."); break; }
                    String nameInput = readText("New team name (blank keeps current): ");
                    String categoriesInput = readText("New supported categories, comma-separated (blank keeps current): ");
                    String skillsInput = readText("New skills, comma-separated (blank keeps current): ");
                    String officerInput = readText("New officer IDs, comma-separated (blank keeps current): ");
                    String equipmentInput = readText("New equipment IDs, comma-separated (blank keeps current): ");
                    String statusInput = readText("New status AVAILABLE/ASSIGNED/UNAVAILABLE (blank keeps current): ");
                    String capacityInput = readText("New maximum capacity (blank keeps current): ");

                    List<RescueOfficer> members = officerInput.isBlank()
                            ? old.getMembers() : resolveOfficers(officerInput);
                    List<Equipment> teamEquipment = equipmentInput.isBlank()
                            ? old.getEquipment() : resolveEquipment(equipmentInput);
                    List<String> categories = categoriesInput.isBlank()
                            ? old.getSupportedCategories() : parseList(categoriesInput);
                    List<String> skills = skillsInput.isBlank()
                            ? old.getSkills() : parseList(skillsInput);
                    TeamStatus status = statusInput.isBlank()
                            ? old.getStatus() : TeamStatus.fromString(statusInput);
                    int capacity = capacityInput.isBlank()
                            ? old.getMaxSimultaneousIncidents() : Integer.parseInt(capacityInput);

                    RescueTeam replacement = new RescueTeam(
                            old.getTeamId(), nameInput.isBlank() ? old.getTeamName() : nameInput,
                            members, categories, skills, teamEquipment, status, capacity);
                    for (RescueIncident assigned : old.getAssignedIncidents()) {
                        replacement.addAssignedIncident(assigned);
                        assigned.setAssignedTeam(replacement);
                    }
                    List<RescueTeam> changedTeams = new ArrayList<>(manager.getAllTeams());
                    changedTeams.remove(old);
                    changedTeams.add(replacement);
                    rebuildManager(changedTeams, manager.getAllIncidents());
                    saveAllData();
                    System.out.println("Team updated; incident assignments preserved.");
                }
                case 3 -> {
                    String id = readText("Team ID to delete: ");
                    RescueTeam t = findTeam(id);
                    if (t == null) { System.out.println("Team not found."); break; }
                    if (!t.getAssignedIncidents().isEmpty()) { System.out.println("Cannot delete a team with assigned incidents."); break; }
                    List<RescueTeam> remaining = new ArrayList<>(manager.getAllTeams());
                    remaining.remove(t);
                    rebuildManager(remaining, manager.getAllIncidents());
                    saveAllData();
                    System.out.println("Team deleted.");
                }
                case 4 -> active = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private RescueTeam findTeam(String id) {
        for (RescueTeam t : manager.getAllTeams()) if (t.getTeamId().equalsIgnoreCase(id)) return t;
        return null;
    }

    private List<RescueOfficer> resolveOfficers(String input) {
        List<RescueOfficer> result = new ArrayList<>();
        for (String id : parseList(input)) {
            Person person = findPerson(id);
            if (!(person instanceof RescueOfficer officer)) {
                throw new IllegalArgumentException("Rescue officer not found: " + id);
            }
            result.add(officer);
        }
        return result;
    }

    private List<Equipment> resolveEquipment(String input) {
        List<Equipment> result = new ArrayList<>();
        for (String id : parseList(input)) {
            Equipment item = findEquipment(id);
            if (item == null) throw new IllegalArgumentException("Equipment not found: " + id);
            result.add(item);
        }
        return result;
    }

    private void manageIncidents() {
        boolean active = true;
        while (active) {
            System.out.println("\n--- INCIDENT MANAGEMENT ---");
            System.out.println("1. View incidents  2. Update incident  3. Delete incident  4. Back");
            switch (readInt("Choice: ")) {
                case 1 -> viewIncidents();
                case 2 -> {
                    RescueIncident i = manager.getIncidentById(readText("Incident ID: "));
                    if (i == null) { System.out.println("Incident not found."); break; }
                    i.setLocation(readText("New location: "));
                    i.setImmediateDanger(readYesNo("Immediate danger? "));
                    System.out.println("Statuses: " + Arrays.toString(IncidentStatus.values()));
                    manager.updateIncidentStatus(i, IncidentStatus.fromString(readText("New status: ")));
                    saveAllData();
                    System.out.println("Incident updated.");
                }
                case 3 -> {
                    String id = readText("Incident ID to delete: ");
                    RescueIncident target = manager.getIncidentById(id);
                    if (target == null) { System.out.println("Incident not found."); break; }
                    if (target.getAssignedTeam() != null) {
                        target.getAssignedTeam().removeAssignedIncident(target);
                    }
                    List<RescueIncident> remaining = new ArrayList<>(manager.getAllIncidents());
                    remaining.remove(target);
                    rebuildManager(manager.getAllTeams(), remaining);
                    saveAllData();
                    System.out.println("Incident deleted.");
                }
                case 4 -> active = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void rebuildManager(List<RescueTeam> teams, List<RescueIncident> incidents) {
        IncidentManager replacement = new IncidentManager();
        for (RescueTeam team : teams) replacement.addTeam(team);
        for (RescueIncident incident : incidents) replacement.addIncident(incident);
        manager = replacement;
    }

    // =====================================================
    // CSV IMPORT
    // =====================================================

    private void importCsvData() {

        System.out.println("\n--- IMPORT CSV DATA ---");

        String folder = readText(
                "Enter folder path containing any CSV files to import: "
        );

        if (folder.isBlank()) {
            System.out.println("Folder path cannot be empty.");
            return;
        }

        Path importDirectory = Path.of(folder);

        try {

            loadDataFromDirectory(importDirectory);

            saveAllData();

            System.out.println(
                    "CSV data imported successfully."
            );

        } catch (IOException | RuntimeException e) {

            System.out.println(
                    "CSV import failed: " + e.getMessage()
            );
        }
    }

    // =====================================================
    // OFFICER REGISTRATION
    // =====================================================

    private void registerOfficer() {

        System.out.println("\n--- REGISTER RESCUE OFFICER ---");

        String id = readText("Officer ID: ");
        String name = readText("Officer name: ");
        String contact = readText("Contact number: ");
        String email = readText("Email: ");
        String position = readText("Position: ");
        String username = readText("Username: ");
        String password = readText("Password: ");

        if (usernameExists(username)) {
            System.out.println("Username already exists.");
            return;
        }

        if (personIdExists(id)) {
            System.out.println("Person ID already exists.");
            return;
        }

        RescueOfficer officer = new RescueOfficer(
                id, name, contact, email, position
        );

        officer.setUsername(username);
        officer.setPassword(password);

        people.add(officer);

        saveAllData();

        System.out.println(
                "Rescue officer registered successfully!"
        );
    }

    // =====================================================
    // REPORTER MENU
    // =====================================================

    private void reporterMenu(Reporter reporter) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== REPORTER MENU =====");

            System.out.println("1. Register Rescue Incident");
            System.out.println("2. View My Incidents");
            System.out.println("3. Logout");

            int choice = readInt("Enter choice: ");

            try {

                switch (choice) {

                    case 1 -> registerIncident(reporter);
                    case 2 -> viewReporterIncidents(reporter);
                    case 3 -> running = false;

                    default -> System.out.println("Invalid choice.");
                }

            } catch (RuntimeException e) {

                System.out.println(
                        "Operation failed: " + e.getMessage()
                );
            }
        }
    }

    // =====================================================
    // INCIDENT REGISTRATION
    // =====================================================

    private void registerIncident(Person reporter) {

        System.out.println("\n--- REGISTER RESCUE INCIDENT ---");

        String incidentId = readText("Incident ID: ");

        if (incidentExists(incidentId)) {
            System.out.println("Incident ID already exists.");
            return;
        }

        String animalId = readText("Animal ID: ");

        if (animalExists(animalId)) {
            System.out.println("Animal ID already exists.");
            return;
        }

        String category = readText("Animal category: ");
        String condition = readText("Animal condition: ");
        String requirements = readText("Special requirements: ");

        int number = readInt("Number of animals: ");

        String location = readText("Location: ");

        boolean danger = readYesNo(
                "Is the animal in immediate danger? "
        );

        String risk = readText(
                "Environmental risk (Low/Medium/High): "
        );

        Animal animal = new Animal(
                animalId,
                category,
                condition,
                requirements
        );

        RescueIncident incident = new RescueIncident(
                incidentId,
                animal,
                number,
                location,
                danger,
                risk,
                reporter
        );

        manager.addIncident(incident);

        saveAllData();

        System.out.println("Incident registered successfully!");
        System.out.println("Incident ID: " + incident.getIncidentId());
        System.out.println("Priority: " + incident.getPriority());
        System.out.println("Status: " + incident.getStatus());
    }

    private boolean incidentExists(String id) {

        for (RescueIncident incident : manager.getAllIncidents()) {

            if (incident.getIncidentId().equalsIgnoreCase(id)) {
                return true;
            }
        }

        return false;
    }

    private boolean animalExists(String id) {

        for (Animal animal : animals) {

            if (animal.getAnimalId().equalsIgnoreCase(id)) {
                return true;
            }
        }

        for (RescueIncident incident : manager.getAllIncidents()) {

            if (incident.getAnimal().getAnimalId().equalsIgnoreCase(id)) {
                return true;
            }
        }

        return false;
    }

    private void viewReporterIncidents(Reporter reporter) {

        System.out.println("\n--- MY INCIDENTS ---");

        boolean found = false;

        for (RescueIncident incident : manager.getAllIncidents()) {

            Person reportedBy = incident.getReportedBy();

            if (reportedBy != null
                    && reportedBy.getPersonId().equalsIgnoreCase(
                    reporter.getPersonId())) {

                found = true;

                System.out.println("--------------------------");

                System.out.println(
                        "Incident ID: " + incident.getIncidentId()
                );

                System.out.println(
                        "Location: " + incident.getLocation()
                );

                System.out.println(
                        "Priority: " + incident.getPriority()
                );

                System.out.println(
                        "Status: " + incident.getStatus()
                );
            }
        }

        if (!found) {
            System.out.println(
                    "You have not registered any incidents."
            );
        }
    }

    // =====================================================
    // OFFICER MENU
    // =====================================================

    private void officerMenu(RescueOfficer officer) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== RESCUE OFFICER MENU =====");

            System.out.println("1. View My Assigned Incidents");
            System.out.println("2. Report Rescue Incident");
            System.out.println("3. Logout");

            int choice = readInt("Enter choice: ");

            try {

                switch (choice) {

                    case 1 -> viewOfficerIncidents(officer);
                    case 2 -> registerIncident(officer);
                    case 3 -> running = false;

                    default -> System.out.println("Invalid choice.");
                }

            } catch (RuntimeException e) {

                System.out.println(
                        "Operation failed: " + e.getMessage()
                );
            }
        }
    }

    private void viewOfficerIncidents(RescueOfficer officer) {

        System.out.println("\n--- MY ASSIGNED INCIDENTS ---");

        boolean found = false;

        for (RescueTeam team : manager.getAllTeams()) {

            for (RescueOfficer member : team.getMembers()) {

                if (member.getPersonId().equalsIgnoreCase(
                        officer.getPersonId())) {

                    for (RescueIncident incident :
                            team.getAssignedIncidents()) {

                        found = true;

                        System.out.println("--------------------------");

                        System.out.println(
                                "Team: " + team.getTeamName()
                        );

                        System.out.println(
                                "Incident ID: " + incident.getIncidentId()
                        );

                        System.out.println(
                                "Location: " + incident.getLocation()
                        );

                        System.out.println(
                                "Priority: " + incident.getPriority()
                        );

                        System.out.println(
                                "Status: " + incident.getStatus()
                        );
                    }
                }
            }
        }

        if (!found) {
            System.out.println(
                    "No incidents currently assigned to you."
            );
        }
    }

    // =====================================================
    // TEAM MANAGEMENT
    // =====================================================

    private void registerTeam() {

        System.out.println("\n--- REGISTER RESCUE TEAM ---");

        String id = readText("Team ID: ");

        for (RescueTeam existing : manager.getAllTeams()) {

            if (existing.getTeamId().equalsIgnoreCase(id)) {
                System.out.println("Team ID already exists.");
                return;
            }
        }

        String name = readText("Team name: ");

        String categoriesInput = readText(
                "Supported animal categories (comma separated): "
        );

        String skillsInput = readText(
                "Team skills (comma separated): "
        );

        int capacity = readInt(
                "Maximum simultaneous incidents: "
        );

        List<String> categories = parseList(categoriesInput);
        List<String> skills = parseList(skillsInput);

        List<RescueOfficer> members = new ArrayList<>();

        System.out.println("\nAvailable rescue officers:");

        for (Person person : people) {

            if (person instanceof RescueOfficer officer) {

                System.out.println(
                        officer.getPersonId() + " - "
                                + officer.getName()
                );
            }
        }

        String officerIds = readText(
                "Enter officer IDs separated by commas (or leave blank): "
        );

        for (String officerId : parseList(officerIds)) {

            RescueOfficer selected = null;

            for (Person person : people) {

                if (person instanceof RescueOfficer officer
                        && officer.getPersonId().equalsIgnoreCase(officerId)) {

                    selected = officer;
                    break;
                }
            }

            if (selected == null) {

                System.out.println(
                        "Officer not found: " + officerId
                );

                return;
            }

            members.add(selected);
        }

        RescueTeam team = new RescueTeam(
                id,
                name,
                members,
                categories,
                skills,
                List.of(),
                TeamStatus.AVAILABLE,
                capacity
        );

        manager.addTeam(team);

        saveAllData();

        System.out.println("Rescue team registered successfully!");
    }

    private void viewTeams() {

        System.out.println("\n--- ALL RESCUE TEAMS ---");

        List<RescueTeam> teams = manager.getAllTeams();

        if (teams.isEmpty()) {

            System.out.println("No rescue teams registered.");
            return;
        }

        for (RescueTeam team : teams) {

            System.out.println("--------------------------");

            System.out.println("Team ID: " + team.getTeamId());
            System.out.println("Team name: " + team.getTeamName());
            System.out.println("Status: " + team.getStatus());

            System.out.println(
                    "Members: " + team.getMembers().size()
            );

            System.out.println(
                    "Current workload: " + team.getCurrentWorkload()
            );

            System.out.println(
                    "Maximum capacity: "
                            + team.getMaxSimultaneousIncidents()
            );
        }
    }

    // =====================================================
    // TEAM MATCHING
    // =====================================================

    private void findSuitableTeams() {

        System.out.println("\n--- FIND SUITABLE TEAMS ---");

        String id = readText("Enter incident ID: ");

        RescueIncident incident = manager.getIncidentById(id);

        if (incident == null) {
            System.out.println("Incident not found.");
            return;
        }

        List<RescueTeam> suitable =
                manager.findTeamsForIncident(incident);

        if (suitable.isEmpty()) {

            System.out.println("No suitable teams found.");
            return;
        }

        for (RescueTeam team : suitable) {

            System.out.println(
                    "Team ID: " + team.getTeamId()
                            + " | Name: " + team.getTeamName()
            );
        }
    }

    // =====================================================
    // TEAM ASSIGNMENT
    // =====================================================

    private void assignTeam() {

        System.out.println("\n--- ASSIGN RESCUE TEAM ---");

        String incidentId = readText("Incident ID: ");
        String teamId = readText("Team ID: ");

        RescueIncident incident =
                manager.getIncidentById(incidentId);

        if (incident == null) {
            System.out.println("Incident not found.");
            return;
        }

        RescueTeam selectedTeam = null;

        for (RescueTeam team : manager.getAllTeams()) {

            if (team.getTeamId().equalsIgnoreCase(teamId)) {
                selectedTeam = team;
                break;
            }
        }

        if (selectedTeam == null) {
            System.out.println("Team not found.");
            return;
        }

        boolean assigned =
                manager.assignTeam(incident, selectedTeam);

        if (assigned) {

            saveAllData();

            System.out.println("Team assigned successfully!");

        } else {

            System.out.println("Team assignment unsuccessful.");

            System.out.println(
                    "Check team suitability and availability."
            );
        }
    }

    // =====================================================
    // INCIDENT STATUS
    // =====================================================

    private void updateStatus() {

        System.out.println("\n--- UPDATE INCIDENT STATUS ---");

        String id = readText("Incident ID: ");

        if (manager.getIncidentById(id) == null) {
            System.out.println("Incident not found.");
            return;
        }

        System.out.println("Available statuses:");

        for (IncidentStatus status : IncidentStatus.values()) {
            System.out.println("- " + status);
        }

        String statusInput = readText("Enter new status: ");

        IncidentStatus status = IncidentStatus.fromString(statusInput);

        manager.updateIncidentStatus(id, status);

        saveAllData();

        System.out.println(
                "Incident status updated successfully!"
        );
    }

    // =====================================================
    // VIEW INCIDENTS
    // =====================================================

    private void viewIncidents() {

        System.out.println("\n--- ALL RESCUE INCIDENTS ---");

        List<RescueIncident> incidents =
                manager.getAllIncidents();

        if (incidents.isEmpty()) {

            System.out.println("No incidents registered.");
            return;
        }

        for (RescueIncident incident : incidents) {

            System.out.println("--------------------------");

            System.out.println(
                    "Incident ID: " + incident.getIncidentId()
            );

            System.out.println(
                    "Animal ID: " + incident.getAnimal().getAnimalId()
            );

            System.out.println(
                    "Reported by: "
                            + (incident.getReportedBy() == null
                            ? "Unknown"
                            : incident.getReportedBy().getName())
            );

            System.out.println(
                    "Priority: " + incident.getPriority()
            );

            System.out.println(
                    "Status: " + incident.getStatus()
            );

            System.out.println(
                    "Location: " + incident.getLocation()
            );
        }
    }

    // =====================================================
    // INPUT HELPERS
    // =====================================================

    private List<String> parseList(String input) {

        if (input == null || input.isBlank()) {
            return List.of();
        }

        return Arrays.stream(input.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    private String readText(String message) {

        System.out.print(message);

        return scanner.nextLine().trim();
    }

    private int readInt(String message) {

        while (true) {

            try {

                return Integer.parseInt(readText(message));

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number."
                );
            }
        }
    }

    private boolean readYesNo(String message) {

        while (true) {

            String answer = readText(message + "(yes/no): ");

            if (answer.equalsIgnoreCase("yes")) {
                return true;
            }

            if (answer.equalsIgnoreCase("no")) {
                return false;
            }

            System.out.println("Please enter yes or no.");
        }
    }
}
