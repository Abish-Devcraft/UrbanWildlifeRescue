
package main;

import exception.MissingEquipmentException;
import exception.TeamUnavailableException;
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

    public final Scanner scanner = new Scanner(System.in);

    public IncidentManager manager = new IncidentManager();

    public final List<Person> people = new ArrayList<>();
    public final List<Animal> animals = new ArrayList<>();
    public final List<Equipment> equipment = new ArrayList<>();

    public final AnimalFileManager animalFileManager =
            new AnimalFileManager();

    public final EquipmentFileManager equipmentFileManager =
            new EquipmentFileManager();

    public final PersonFileManager personFileManager =
            new PersonFileManager();

    public final TeamFileManager teamFileManager =
            new TeamFileManager();

    public final IncidentFileManager incidentFileManager =
            new IncidentFileManager();

    public final Path dataDirectory = Path.of("data");

    public final Path animalsPath = dataDirectory.resolve("animals.csv");
    public final Path equipmentPath = dataDirectory.resolve("equipment.csv");
    public final Path peoplePath = dataDirectory.resolve("people.csv");
    public final Path teamsPath = dataDirectory.resolve("teams.csv");
    public final Path incidentsPath = dataDirectory.resolve("incidents.csv");

    public boolean persistenceReady = true;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public MainMenu() {
        initializeData();
    }



    public void initializeData() {

        try {
            Files.createDirectories(dataDirectory);

            System.out.println("\n--- SYSTEM INITIALIZATION ---");
            System.out.println("Data directory: " + dataDirectory.toAbsolutePath());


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
                manager.loadIncident(incident);
            }

            persistenceReady = true;

            saveAllData();

            System.out.println("\nSystem initialization completed.");
            System.out.println("Accounts loaded: " + people.size());

        } catch (IOException | RuntimeException e) {

            persistenceReady = false;

            System.out.println("\n!!! INITIALIZATION FAILED !!!");
            System.out.println("Reason: " + e.getMessage());

            e.printStackTrace();

            System.out.println("CSV saving is disabled to protect your data.");
        }
    }



    public void createDefaultCoordinator(String id) {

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

    public void ensureDefaultCoordinator() {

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


    public void loadDataFromDirectory(Path directory)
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
    public List<RescueTeam> loadTeamsAutomatically(Path file) throws IOException {
        return loadTeamsAutomatically(file, equipment, people);
    }

    public List<RescueTeam> loadTeamsAutomatically(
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

    public void mergeTeamOfficersIntoPeople(List<RescueTeam> teams) {
        mergeOfficers(people, teams);
    }

    public List<RescueIncident> loadIncidentsAutomatically(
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

    public void mergeIncidentRecordsIntoMasters(List<RescueIncident> incidents) {
        mergeIncidentRecordsIntoMasters(incidents, animals, people);
    }

    public void mergeIncidentRecordsIntoMasters(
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

    public void mergeOfficers(List<Person> targetPeople, List<RescueTeam> teams) {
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



    public void saveAllData() {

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

    public List<Animal> collectAnimals() {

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

    public List<Equipment> collectEquipment() {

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



    public void login() {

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

                person.showMenu(this);

                return;
            }
        }

        System.out.println("Invalid username or password.");
    }




    public void registerReporter() {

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



    public boolean usernameExists(String username) {

        for (Person person : people) {

            if (person.getUsername() != null
                    && person.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }

        return false;
    }

    public boolean personIdExists(String id) {

        for (Person person : people) {

            if (person.getPersonId().equalsIgnoreCase(id)) {
                return true;
            }
        }

        return false;
    }





    // =====================================================
    // COORDINATOR CRUD MENUS
    // =====================================================















    public void rebuildManager(List<RescueTeam> teams, List<RescueIncident> incidents) {
        IncidentManager replacement = new IncidentManager();
        for (RescueTeam team : teams) replacement.addTeam(team);
        for (RescueIncident incident : incidents) replacement.addIncident(incident);
        manager = replacement;
    }
























    // =====================================================
    // TEAM MATCHING
    // =====================================================












    public List<String> parseList(String input) {

        if (input == null || input.isBlank()) {
            return List.of();
        }

        return Arrays.stream(input.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    public String readText(String message) {

        System.out.print(message);

        return scanner.nextLine().trim();
    }

    public int readInt(String message) {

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

    public boolean readYesNo(String message) {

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
