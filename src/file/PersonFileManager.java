
package file;

import model.Person;
import model.Reporter;
import model.RescueOfficer;
import model.RescueCoordinator;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PersonFileManager {

    private static final String[] HEADERS = {
            "personId",
            "name",
            "contactNumber",
            "email",
            "role",
            "username",
            "passwordHash",
            "reporterType",
            "position"
    };

    public void savePeople(List<Person> people,
                           Path filePath) throws IOException {

        if (people == null) {
            throw new IllegalArgumentException(
                    "People list cannot be null."
            );
        }

        List<String[]> rows = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        rows.add(HEADERS);

        for (Person person : people) {

            if (person == null) {
                throw new IllegalArgumentException(
                        "Person cannot be null."
                );
            }

            String id = person.getPersonId();

            if (id == null || id.isBlank()
                    || !ids.add(id.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException(
                        "Invalid or duplicate person ID: " + id
                );
            }

            String reporterType = "";
            String position = "";

            if (person instanceof Reporter reporter) {
                reporterType = reporter.getReporterType();
            }

            if (person instanceof RescueOfficer officer) {
                position = officer.getPosition();
            }

            String[] row = {
                    person.getPersonId(),
                    person.getName(),
                    person.getContactNumber(),
                    person.getEmail(),
                    person.getRole(),
                    person.getUsername() == null ? "" : person.getUsername(),
                    person.getPasswordHash() == null ? "" : person.getPasswordHash(),
                    reporterType,
                    position
            };

            rows.add(row);
        }

        CsvUtil.writeCsv(filePath, rows);
    }

    public List<Person> loadPeople(Path filePath) throws IOException {

        List<String[]> rows = CsvUtil.readCsv(filePath);

        List<Person> people = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        if (rows.isEmpty()) {
            throw new IOException("People CSV is empty.");
        }

        if (!java.util.Arrays.equals(rows.get(0), HEADERS)) {
            throw new IOException("Invalid people CSV headers.");
        }

        for (int i = 1; i < rows.size(); i++) {

            String[] row = rows.get(i);

            if (row.length != HEADERS.length) {
                throw new IOException(
                        "Invalid people CSV row at line " + (i + 1)
                );
            }

            try {
                String personId = row[0];

                if (personId == null || personId.isBlank()) {
                    throw new IOException(
                            "Empty person ID at CSV line " + (i + 1)
                    );
                }

                if (!ids.add(personId.toLowerCase(Locale.ROOT))) {
                    throw new IOException(
                            "Duplicate person ID at CSV line "
                                    + (i + 1) + ": " + personId
                    );
                }

                String name = row[1];
                String contact = row[2];
                String email = row[3];
                String role = row[4];
                String username = row[5];
                String passwordHash = row[6];

                Person person;

                switch (role) {

                    case "Reporter":
                        person = new Reporter(
                                personId,
                                name,
                                contact,
                                email,
                                row[7]
                        );
                        break;

                    case "Rescue Officer":
                        person = new RescueOfficer(
                                personId,
                                name,
                                contact,
                                email,
                                row[8]
                        );
                        break;

                    case "Rescue Coordinator":
                        person = new RescueCoordinator(
                                personId,
                                name,
                                contact,
                                email
                        );
                        break;

                    default:
                        throw new IOException(
                                "Unknown person role at CSV line "
                                        + (i + 1) + ": " + role
                        );
                }

                if (!username.isBlank()) {
                    person.setUsername(username);
                }

                if (!passwordHash.isBlank()) {
                    person.setPasswordHash(passwordHash);
                }

                people.add(person);

            } catch (IllegalArgumentException e) {
                throw new IOException(
                        "Invalid person data at CSV line "
                                + (i + 1) + ": " + e.getMessage(),
                        e
                );
            }
        }

        return people;
    }
}
