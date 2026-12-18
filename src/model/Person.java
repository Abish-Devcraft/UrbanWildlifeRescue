
package model;

import exception.*;
import file.*;
import main.MainMenu;
import service.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public abstract class Person {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private String personId;
    private String name;
    private String contactNumber;
    private String email;

    private String username;

    // Raw password is retained temporarily for compatibility.
    // Only the hash will be persisted.
    private String password;
    private String passwordHash;

    public Person(String personId, String name,
                  String contactNumber, String email) {

        validatePerson(personId, name, contactNumber, email);

        this.personId = personId.trim();
        this.name = name.trim();
        this.contactNumber = contactNumber.trim();
        this.email = email.trim();
    }

    private void validatePerson(String personId, String name,
                                String contactNumber, String email) {

        if (personId == null || personId.isBlank()) {
            throw new IllegalArgumentException(
                    "Person ID cannot be empty.");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Person name cannot be empty.");
        }

        if (contactNumber == null ||
                !contactNumber.trim().matches("\\+?[0-9]{9,15}")) {
            throw new IllegalArgumentException(
                    "Enter a valid contact number.");
        }

        if (email == null ||
                !email.trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException(
                    "Enter a valid email address.");
        }
    }

    public String getPersonId() {
        return personId;
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }

    // Legacy getter. Do not use this for persistence.
    public String getPassword() {
        return password;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setUsername(String username) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username cannot be empty.");
        }

        this.username = username.trim();
    }

    public void setPassword(String password) {

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Password cannot be empty.");
        }

        this.password = password;
        this.passwordHash = hashPassword(password);
    }

    public void setPasswordHash(String passwordHash) {

        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Password hash cannot be empty.");
        }

        String[] parts = passwordHash.split("\\$");

        if (parts.length != 4 || !parts[0].equals("PBKDF2")) {
            throw new IllegalArgumentException(
                    "Invalid password hash format.");
        }

        this.passwordHash = passwordHash;
        this.password = null;
    }

    public boolean verifyPassword(String enteredPassword) {

        if (enteredPassword == null || passwordHash == null) {
            return false;
        }

        String[] parts = passwordHash.split("\\$");

        if (parts.length != 4 || !parts[0].equals("PBKDF2")) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            byte[] actualHash = deriveKey(
                    enteredPassword,
                    salt,
                    iterations
            );

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (Exception e) {
            return false;
        }
    }

    private String hashPassword(String password) {

        try {
            byte[] salt = new byte[SALT_LENGTH];
            new SecureRandom().nextBytes(salt);

            byte[] hash = deriveKey(password, salt, ITERATIONS);

            return "PBKDF2$" + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to secure password.", e);
        }
    }

    private byte[] deriveKey(String password,
                             byte[] salt,
                             int iterations) throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } finally {
            spec.clearPassword();
        }
    }

    public void setName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Person name cannot be empty.");
        }

        this.name = name.trim();
    }

    public void setContactNumber(String contactNumber) {

        if (contactNumber == null ||
                !contactNumber.trim().matches("\\+?[0-9]{9,15}")) {
            throw new IllegalArgumentException(
                    "Enter a valid contact number.");
        }

        this.contactNumber = contactNumber.trim();
    }

    public void setEmail(String email) {

        if (email == null ||
                !email.trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException(
                    "Enter a valid email address.");
        }

        this.email = email.trim();
    }

    public abstract String getRole();

    /** Application context set when the user logs in (used by role actions). */
    protected MainMenu app;

    /** Each role shows its own menu and runs until the user logs out. */
    public abstract void showMenu(MainMenu app);


    public void reportIncident() {

        System.out.println("\n--- REGISTER RESCUE INCIDENT ---");

        String incidentId = app.readText("Incident ID: ");

        if (incidentExists(incidentId)) {
            System.out.println("Incident ID already exists.");
            return;
        }

        String animalId = app.readText("Animal ID: ");

        if (animalExists(animalId)) {
            System.out.println("Animal ID already exists.");
            return;
        }

        String category = app.readText("Animal category: ");
        String condition = app.readText("Animal condition: ");
        String requirements = app.readText("Special requirements: ");

        int number = app.readInt("Number of animals: ");

        String location = app.readText("Location: ");

        boolean danger = app.readYesNo(
                "Is the animal in immediate danger? "
        );

        String risk = app.readText(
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
                this
        );

        app.manager.addIncident(incident);

        app.saveAllData();

        System.out.println("Incident registered successfully!");
        System.out.println("Incident ID: " + incident.getIncidentId());
        System.out.println("Priority: " + incident.getPriority());
        System.out.println("Status: " + incident.getStatus());
    }

    protected boolean incidentExists(String id) {

        for (RescueIncident incident : app.manager.getAllIncidents()) {

            if (incident.getIncidentId().equalsIgnoreCase(id)) {
                return true;
            }
        }

        return false;
    }

    protected boolean animalExists(String id) {

        for (Animal animal : app.animals) {

            if (animal.getAnimalId().equalsIgnoreCase(id)) {
                return true;
            }
        }

        for (RescueIncident incident : app.manager.getAllIncidents()) {

            if (incident.getAnimal().getAnimalId().equalsIgnoreCase(id)) {
                return true;
            }
        }

        return false;
    }

}
