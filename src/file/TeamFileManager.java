
package file;

import model.Equipment;
import model.RescueOfficer;
import model.RescueTeam;
import model.TeamStatus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class TeamFileManager {

    private static final String[] HEADERS = {
            "teamId",
            "teamName",
            "status",
            "maxSimultaneousIncidents",
            "supportedCategories",
            "skills",
            "members",
            "equipment"
    };

    private String encode(String value) {

        if (value == null) {
            value = "";
        }

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        value.getBytes(StandardCharsets.UTF_8)
                );
    }

    private String decode(String value) {

        if (value == null || value.isEmpty()) {
            return "";
        }

        byte[] decoded = Base64.getUrlDecoder().decode(value);

        return new String(decoded, StandardCharsets.UTF_8);
    }

    private String encodeStringList(List<String> values) {

        List<String> encodedValues = new ArrayList<>();

        for (String value : values) {
            encodedValues.add(encode(value));
        }

        return String.join(";", encodedValues);
    }

    private List<String> decodeStringList(String value) {

        List<String> decodedValues = new ArrayList<>();

        if (value == null || value.isEmpty()) {
            return decodedValues;
        }

        String[] parts = value.split(";", -1);

        for (String part : parts) {
            decodedValues.add(decode(part));
        }

        return decodedValues;
    }

    public void saveTeams(
            List<RescueTeam> teams,
            Path filePath) throws IOException {

        List<String[]> rows = new ArrayList<>();

        rows.add(HEADERS);

        for (RescueTeam team : teams) {

            List<String> members = new ArrayList<>();

            for (RescueOfficer officer : team.getMembers()) {

                String member = String.join("~",
                        encode(officer.getPersonId()),
                        encode(officer.getName()),
                        encode(officer.getContactNumber()),
                        encode(officer.getEmail()),
                        encode(officer.getPosition())
                );

                members.add(member);
            }

            List<String> equipmentItems = new ArrayList<>();

            for (Equipment equipment : team.getEquipment()) {

                String item = String.join("~",
                        encode(equipment.getEquipmentId()),
                        encode(equipment.getEquipmentName()),
                        encode(equipment.getEquipmentCategory()),
                        encode(equipment.getCondition()),
                        encode(String.valueOf(equipment.isAvailable()))
                );

                equipmentItems.add(item);
            }

            String[] row = {
                    encode(team.getTeamId()),
                    encode(team.getTeamName()),
                    encode(team.getStatus().name()),
                    String.valueOf(
                            team.getMaxSimultaneousIncidents()),
                    encodeStringList(team.getSupportedCategories()),
                    encodeStringList(team.getSkills()),
                    String.join(";", members),
                    String.join(";", equipmentItems)
            };

            rows.add(row);
        }

        CsvUtil.writeCsv(filePath, rows);
    }

    public List<RescueTeam> loadTeams(
            Path filePath) throws IOException {

        List<String[]> rows = CsvUtil.readCsv(filePath);

        List<RescueTeam> teams = new ArrayList<>();

        for (int i = 1; i < rows.size(); i++) {

            String[] row = rows.get(i);

            if (row.length < HEADERS.length) {
                throw new IOException(
                        "Invalid team CSV record at row " + (i + 1));
            }

            List<RescueOfficer> members = new ArrayList<>();

            if (!row[6].isEmpty()) {

                String[] memberRecords = row[6].split(";", -1);

                for (String record : memberRecords) {

                    String[] values = record.split("~", -1);

                    if (values.length != 5) {
                        throw new IOException(
                                "Invalid rescue officer record.");
                    }

                    RescueOfficer officer = new RescueOfficer(
                            decode(values[0]),
                            decode(values[1]),
                            decode(values[2]),
                            decode(values[3]),
                            decode(values[4])
                    );

                    members.add(officer);
                }
            }

            List<Equipment> equipmentItems = new ArrayList<>();

            if (!row[7].isEmpty()) {

                String[] equipmentRecords =
                        row[7].split(";", -1);

                for (String record : equipmentRecords) {

                    String[] values = record.split("~", -1);

                    if (values.length != 5) {
                        throw new IOException(
                                "Invalid equipment record.");
                    }

                    Equipment equipment = new Equipment(
                            decode(values[0]),
                            decode(values[1]),
                            decode(values[2]),
                            decode(values[3]),
                            Boolean.parseBoolean(decode(values[4]))
                    );

                    equipmentItems.add(equipment);
                }
            }

            RescueTeam team = new RescueTeam(
                    decode(row[0]),
                    decode(row[1]),
                    members,
                    decodeStringList(row[4]),
                    decodeStringList(row[5]),
                    equipmentItems,
                    TeamStatus.fromString(decode(row[2])),
                    Integer.parseInt(row[3])
            );

            teams.add(team);
        }

        return teams;
    }
}
