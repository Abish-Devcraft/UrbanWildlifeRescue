
package model;

import exception.*;
import file.*;
import main.MainMenu;
import service.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


public class RescueCoordinator extends Person {

    public RescueCoordinator(String personId, String name,
                             String contactNumber, String email) {

        super(personId, name, contactNumber, email);
    }


    @Override
    public String getRole() {
        return "Rescue Coordinator";
    }

    @Override
    public void showMenu(MainMenu app) {
        this.app = app;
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
            System.out.println("16. Run Concurrent Processing");
            System.out.println("17. GENERATE REPORT");
            System.out.println("18. Exit");


            int choice = app.readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> viewIncidents();
                    case 2 -> registerOfficer();
                    case 3 -> registerTeam();
                    case 4 -> viewTeams();
                    case 5 -> findSuitableTeams();
                    case 6 -> assignTeam();
                    case 7 -> updateStatus();
                    case 8 -> reportIncident();
                    case 9 -> importCsvData();
                    case 10 -> manageAnimals();
                    case 11 -> manageEquipment();
                    case 12 -> managePeople();
                    case 13 -> manageTeams();
                    case 14 -> manageIncidents();
                    case 15 -> updateCoordinatorProfile();
                    case 16 -> new ConcurrentProcessor().processAllConcurrently(app.manager);
                    case 17 -> generateRescueReport();
                    case 18 -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void viewIncidents() {

        System.out.println("\n--- ALL RESCUE INCIDENTS ---");

        List<RescueIncident> incidents =
                app.manager.getAllIncidents();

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

    private void registerOfficer() {

        System.out.println("\n--- REGISTER RESCUE OFFICER ---");

        String id = app.readText("Officer ID: ");
        String name = app.readText("Officer name: ");
        String contact = app.readText("Contact number: ");
        String email = app.readText("Email: ");
        String position = app.readText("Position: ");
        String username = app.readText("Username: ");
        String password = app.readText("Password: ");

        if (app.usernameExists(username)) {
            System.out.println("Username already exists.");
            return;
        }

        if (app.personIdExists(id)) {
            System.out.println("Person ID already exists.");
            return;
        }

        RescueOfficer officer = new RescueOfficer(
                id, name, contact, email, position
        );

        officer.setUsername(username);
        officer.setPassword(password);

        app.people.add(officer);

        app.saveAllData();

        System.out.println(
                "Rescue officer registered successfully!"
        );
    }

    private void registerTeam() {

        System.out.println("\n--- REGISTER RESCUE TEAM ---");

        String id = app.readText("Team ID: ");

        for (RescueTeam existing : app.manager.getAllTeams()) {

            if (existing.getTeamId().equalsIgnoreCase(id)) {
                System.out.println("Team ID already exists.");
                return;
            }
        }

        String name = app.readText("Team name: ");

        String categoriesInput = app.readText(
                "Supported animal categories (comma separated): "
        );

        String skillsInput = app.readText(
                "Team skills (comma separated): "
        );

        int capacity = app.readInt(
                "Maximum simultaneous incidents: "
        );

        List<String> categories = app.parseList(categoriesInput);
        List<String> skills = app.parseList(skillsInput);

        List<RescueOfficer> members = new ArrayList<>();

        System.out.println("\nAvailable rescue officers:");

        for (Person person : app.people) {

            if (person instanceof RescueOfficer officer) {

                System.out.println(
                        officer.getPersonId() + " - "
                                + officer.getName()
                );
            }
        }

        String officerIds = app.readText(
                "Enter officer IDs separated by commas (or leave blank): "
        );

        for (String officerId : app.parseList(officerIds)) {

            RescueOfficer selected = null;

            for (Person person : app.people) {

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

        app.manager.addTeam(team);

        app.saveAllData();

        System.out.println("Rescue team registered successfully!");
    }

    private void viewTeams() {

        System.out.println("\n--- ALL RESCUE TEAMS ---");

        List<RescueTeam> teams = app.manager.getAllTeams();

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

    private void findSuitableTeams() {

        System.out.println("\n--- FIND SUITABLE TEAMS ---");

        String id = app.readText("Enter incident ID: ");

        RescueIncident incident = app.manager.getIncidentById(id);

        if (incident == null) {
            System.out.println("Incident not found.");
            return;
        }

        List<RescueTeam> suitable =
                app.manager.findTeamsForIncident(incident);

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

    private void assignTeam() {

        System.out.println("\n--- ASSIGN RESCUE TEAM ---");

        String incidentId = app.readText("Incident ID: ");
        String teamId = app.readText("Team ID: ");

        RescueIncident incident =
                app.manager.getIncidentById(incidentId);

        if (incident == null) {
            System.out.println("Incident not found.");
            return;
        }

        RescueTeam selectedTeam = null;

        for (RescueTeam team : app.manager.getAllTeams()) {

            if (team.getTeamId().equalsIgnoreCase(teamId)) {
                selectedTeam = team;
                break;
            }
        }

        if (selectedTeam == null) {
            System.out.println("Team not found.");
            return;
        }

        boolean assigned;

        try {
            assigned = app.manager.assignTeam(incident, selectedTeam);

        } catch (TeamUnavailableException
                 | MissingEquipmentException e) {

            System.out.println("Assignment Error: " + e.getMessage());
            return;
        }

        if (assigned) {

            app.saveAllData();

            System.out.println("Team assigned successfully!");

        } else {

            System.out.println("Team assignment unsuccessful.");

            System.out.println(
                    "Check team suitability and availability."
            );
        }
    }

    private void updateStatus() {

        System.out.println("\n--- UPDATE INCIDENT STATUS ---");

        String id = app.readText("Incident ID: ");

        if (app.manager.getIncidentById(id) == null) {
            System.out.println("Incident not found.");
            return;
        }

        System.out.println("Available statuses:");

        for (IncidentStatus status : IncidentStatus.values()) {
            System.out.println("- " + status);
        }

        String statusInput = app.readText("Enter new status: ");

        IncidentStatus status = IncidentStatus.fromString(statusInput);

        app.manager.updateIncidentStatus(id, status);

        app.saveAllData();

        System.out.println(
                "Incident status updated successfully!"
        );
    }

    private void importCsvData() {

        System.out.println("\n--- IMPORT CSV DATA ---");

        String folder = app.readText(
                "Enter folder path containing any CSV files to import: "
        );

        if (folder.isBlank()) {
            System.out.println("Folder path cannot be empty.");
            return;
        }

        Path importDirectory = Path.of(folder);

        try {

            app.loadDataFromDirectory(importDirectory);

            app.saveAllData();

            System.out.println(
                    "CSV data imported successfully."
            );

        } catch (IOException | RuntimeException e) {

            System.out.println(
                    "CSV import failed: " + e.getMessage()
            );
        }
    }

    private void manageAnimals() {
        boolean active = true;
        while (active) {
            System.out.println("\n--- ANIMAL MANAGEMENT ---");
            System.out.println("1. Create animal  2. View animals  3. Update animal  4. Delete animal  5. Back");
            switch (app.readInt("Choice: ")) {
                case 1 -> {
                    String id = app.readText("Animal ID: ");
                    if (animalExists(id)) { System.out.println("Animal ID already exists."); break; }
                    app.animals.add(new Animal(id, app.readText("Category: "),
                            app.readText("Condition: "), app.readText("Special requirements: ")));
                    app.saveAllData();
                    System.out.println("Animal created.");
                }
                case 2 -> {
                    if (app.animals.isEmpty()) System.out.println("No animal master records.");
                    for (Animal a : app.animals) printAnimal(a);
                }
                case 3 -> {
                    Animal a = findAnimal(app.readText("Animal ID: "));
                    if (a == null) { System.out.println("Animal not found."); break; }
                    a.setAnimalCategory(app.readText("New category: "));
                    a.setCondition(app.readText("New condition: "));
                    a.setSpecialRequirements(app.readText("New special requirements: "));
                    app.saveAllData();
                    System.out.println("Animal updated.");
                }
                case 4 -> {
                    String id = app.readText("Animal ID to delete: ");
                    if (isAnimalUsed(id)) { System.out.println("Cannot delete: this animal is linked to an incident."); break; }
                    boolean removed = app.animals.removeIf(a -> a.getAnimalId().equalsIgnoreCase(id));
                    if (removed) { app.saveAllData(); System.out.println("Animal deleted."); }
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
        for (Animal a : app.collectAnimals()) if (a.getAnimalId().equalsIgnoreCase(id)) return a;
        return null;
    }

    private boolean isAnimalUsed(String id) {
        return app.manager.getAllIncidents().stream().anyMatch(i ->
                i.getAnimal().getAnimalId().equalsIgnoreCase(id));
    }

    private void manageEquipment() {
        boolean active = true;
        while (active) {
            System.out.println("\n--- EQUIPMENT MANAGEMENT ---");
            System.out.println("1. Create equipment  2. View equipment  3. Update equipment  4. Delete equipment  5. Back");
            switch (app.readInt("Choice: ")) {
                case 1 -> {
                    String id = app.readText("Equipment ID: ");
                    if (findEquipment(id) != null) { System.out.println("Equipment ID already exists."); break; }
                    app.equipment.add(new Equipment(id, app.readText("Name: "), app.readText("Category: "),
                            app.readText("Condition: "), app.readYesNo("Available? ")));
                    app.saveAllData();
                    System.out.println("Equipment created.");
                }
                case 2 -> {
                    List<Equipment> all = app.collectEquipment();
                    if (all.isEmpty()) System.out.println("No equipment records.");
                    for (Equipment e : all) printEquipment(e);
                }
                case 3 -> {
                    Equipment e = findEquipment(app.readText("Equipment ID: "));
                    if (e == null) { System.out.println("Equipment not found."); break; }
                    e.setEquipmentName(app.readText("New name: "));
                    e.setEquipmentCategory(app.readText("New category: "));
                    e.setCondition(app.readText("New condition: "));
                    e.setAvailable(app.readYesNo("Available? "));
                    app.saveAllData();
                    System.out.println("Equipment updated.");
                }
                case 4 -> {
                    String id = app.readText("Equipment ID to delete: ");
                    boolean used = app.manager.getAllTeams().stream().anyMatch(t ->
                            t.getEquipment().stream().anyMatch(e -> e.getEquipmentId().equalsIgnoreCase(id)));
                    if (used) { System.out.println("Cannot delete: equipment is assigned to a rescue team."); break; }
                    boolean removed = app.equipment.removeIf(e -> e.getEquipmentId().equalsIgnoreCase(id));
                    if (removed) { app.saveAllData(); System.out.println("Equipment deleted."); }
                    else System.out.println("Equipment not found.");
                }
                case 5 -> active = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private Equipment findEquipment(String id) {
        for (Equipment e : app.collectEquipment()) if (e.getEquipmentId().equalsIgnoreCase(id)) return e;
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
            switch (app.readInt("Choice: ")) {
                case 1 -> {
                    for (Person p : app.people) System.out.println(p.getPersonId() + " | " + p.getName()
                            + " | " + p.getRole() + " | username=" + p.getUsername());
                }
                case 2 -> {
                    Person p = findPerson(app.readText("Person ID: "));
                    if (p == null) { System.out.println("Person not found."); break; }
                    p.setName(app.readText("New name: "));
                    p.setContactNumber(app.readText("New contact number: "));
                    p.setEmail(app.readText("New email: "));
                    String username = app.readText("New username (leave blank to keep current): ");
                    if (!username.isBlank() && !username.equalsIgnoreCase(p.getUsername())) {
                        if (app.usernameExists(username)) { System.out.println("Username already exists; username unchanged."); }
                        else p.setUsername(username);
                    }
                    if (p instanceof Reporter r) r.setReporterType(app.readText("Reporter type: "));
                    if (p instanceof RescueOfficer o) o.setPosition(app.readText("Officer position: "));
                    if (app.readYesNo("Change password? ")) p.setPassword(app.readText("New password: "));
                    app.saveAllData();
                    System.out.println("Person updated.");
                }
                case 3 -> {
                    String id = app.readText("Person ID to delete: ");
                    Person p = findPerson(id);
                    if (p == null) { System.out.println("Person not found."); break; }
                    if (p instanceof RescueCoordinator) { System.out.println("Coordinator account cannot be deleted here."); break; }
                    boolean reports = app.manager.getAllIncidents().stream().anyMatch(i -> i.getReportedBy().getPersonId().equalsIgnoreCase(id));
                    boolean member = app.manager.getAllTeams().stream().anyMatch(t -> t.getMembers().stream().anyMatch(o -> o.getPersonId().equalsIgnoreCase(id)));
                    if (reports || member) { System.out.println("Cannot delete: person is referenced by an incident or team."); break; }
                    app.people.remove(p);
                    app.saveAllData();
                    System.out.println("Person deleted.");
                }
                case 4 -> active = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private Person findPerson(String id) {
        for (Person p : app.people) if (p.getPersonId().equalsIgnoreCase(id)) return p;
        return null;
    }

    private void manageTeams() {
        boolean active = true;
        while (active) {
            System.out.println("\n--- RESCUE TEAM MANAGEMENT ---");
            System.out.println("1. View teams  2. Update team availability/capacity  3. Delete team  4. Back");
            switch (app.readInt("Choice: ")) {
                case 1 -> viewTeams();
                case 2 -> {
                    RescueTeam old = findTeam(app.readText("Team ID: "));
                    if (old == null) { System.out.println("Team not found."); break; }
                    String nameInput = app.readText("New team name (blank keeps current): ");
                    String categoriesInput = app.readText("New supported categories, comma-separated (blank keeps current): ");
                    String skillsInput = app.readText("New skills, comma-separated (blank keeps current): ");
                    String officerInput = app.readText("New officer IDs, comma-separated (blank keeps current): ");
                    String equipmentInput = app.readText("New equipment IDs, comma-separated (blank keeps current): ");
                    String statusInput = app.readText("New status AVAILABLE/ASSIGNED/UNAVAILABLE (blank keeps current): ");
                    String capacityInput = app.readText("New maximum capacity (blank keeps current): ");

                    List<RescueOfficer> members = officerInput.isBlank()
                            ? old.getMembers() : resolveOfficers(officerInput);
                    List<Equipment> teamEquipment = equipmentInput.isBlank()
                            ? old.getEquipment() : resolveEquipment(equipmentInput);
                    List<String> categories = categoriesInput.isBlank()
                            ? old.getSupportedCategories() : app.parseList(categoriesInput);
                    List<String> skills = skillsInput.isBlank()
                            ? old.getSkills() : app.parseList(skillsInput);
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
                    List<RescueTeam> changedTeams = new ArrayList<>(app.manager.getAllTeams());
                    changedTeams.remove(old);
                    changedTeams.add(replacement);
                    app.rebuildManager(changedTeams, app.manager.getAllIncidents());
                    app.saveAllData();
                    System.out.println("Team updated; incident assignments preserved.");
                }
                case 3 -> {
                    String id = app.readText("Team ID to delete: ");
                    RescueTeam t = findTeam(id);
                    if (t == null) { System.out.println("Team not found."); break; }
                    if (!t.getAssignedIncidents().isEmpty()) { System.out.println("Cannot delete a team with assigned incidents."); break; }
                    List<RescueTeam> remaining = new ArrayList<>(app.manager.getAllTeams());
                    remaining.remove(t);
                    app.rebuildManager(remaining, app.manager.getAllIncidents());
                    app.saveAllData();
                    System.out.println("Team deleted.");
                }
                case 4 -> active = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private RescueTeam findTeam(String id) {
        for (RescueTeam t : app.manager.getAllTeams()) if (t.getTeamId().equalsIgnoreCase(id)) return t;
        return null;
    }

    private List<RescueOfficer> resolveOfficers(String input) {
        List<RescueOfficer> result = new ArrayList<>();
        for (String id : app.parseList(input)) {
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
        for (String id : app.parseList(input)) {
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
            switch (app.readInt("Choice: ")) {
                case 1 -> viewIncidents();
                case 2 -> {
                    RescueIncident i = app.manager.getIncidentById(app.readText("Incident ID: "));
                    if (i == null) { System.out.println("Incident not found."); break; }
                    i.setLocation(app.readText("New location: "));
                    i.setImmediateDanger(app.readYesNo("Immediate danger? "));
                    System.out.println("Statuses: " + Arrays.toString(IncidentStatus.values()));
                    app.manager.updateIncidentStatus(i, IncidentStatus.fromString(app.readText("New status: ")));
                    app.saveAllData();
                    System.out.println("Incident updated.");
                }
                case 3 -> {
                    String id = app.readText("Incident ID to delete: ");
                    RescueIncident target = app.manager.getIncidentById(id);
                    if (target == null) { System.out.println("Incident not found."); break; }
                    if (target.getAssignedTeam() != null) {
                        target.getAssignedTeam().removeAssignedIncident(target);
                    }
                    List<RescueIncident> remaining = new ArrayList<>(app.manager.getAllIncidents());
                    remaining.remove(target);
                    app.rebuildManager(app.manager.getAllTeams(), remaining);
                    app.saveAllData();
                    System.out.println("Incident deleted.");
                }
                case 4 -> active = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    public void updateCoordinatorProfile() {

        System.out.println("\n--- UPDATE MY COORDINATOR PROFILE ---");
        String name = app.readText("Name: ");
        String contact = app.readText("Contact number: ");
        String email = app.readText("Email: ");
        String username = app.readText("Username: ");
        String newPassword = app.readText("New password (leave blank to keep current): ");

        if (!username.equalsIgnoreCase(this.getUsername())
                && app.usernameExists(username)) {
            System.out.println("That username is already used by another account.");
            return;
        }

        try {
            // Validate all candidate values before modifying the logged-in account.
            RescueCoordinator candidate = new RescueCoordinator(
                    this.getPersonId(), name, contact, email);
            candidate.setUsername(username);
            if (!newPassword.isBlank()) {
                candidate.setPassword(newPassword);
            }

            this.setName(candidate.getName());
            this.setContactNumber(candidate.getContactNumber());
            this.setEmail(candidate.getEmail());
            this.setUsername(candidate.getUsername());
            if (!newPassword.isBlank()) {
                this.setPassword(newPassword);
            }

            app.saveAllData();
            System.out.println("Coordinator profile updated successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Profile was not updated: " + e.getMessage());
        }
    }

    private void generateRescueReport() {
        try {
            Path dir = Path.of("reports");
            Files.createDirectories(dir);
            IncidentReportGenerator gen = new IncidentReportGenerator();
            List<RescueIncident> all = app.manager.getAllIncidents();
            gen.generateCompletedReport(all, dir.resolve("completed_incidents.csv"));
            gen.generatePendingReport(all, dir.resolve("pending_incidents.csv"));
            gen.generateAllIncidentsReport(all, dir.resolve("all_incidents.csv"));
            long done = all.stream().filter(i -> i.getStatus() == IncidentStatus.COMPLETED).count();
            System.out.println("Rescue report saved in /reports. Completed: " + done
                    + ", Pending: " + app.manager.getPendingIncidents().size());
        } catch (IOException e) {
            System.out.println("Report could not be saved: " + e.getMessage());
        }
    }

}
