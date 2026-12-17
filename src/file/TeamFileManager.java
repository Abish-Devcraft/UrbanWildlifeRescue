
package file;

import model.Equipment;
import model.Person;
import model.RescueOfficer;
import model.RescueTeam;
import model.TeamStatus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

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

    // =====================================================
    // ENCODING AND DECODING
    // =====================================================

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

    // =====================================================
    // LEGACY MEMBER METHODS
    // =====================================================

    private String encodeMembers(List<RescueOfficer> officers) {

        List<String> members = new ArrayList<>();

        for (RescueOfficer officer : officers) {

            String member = String.join("~",
                    encode(officer.getPersonId()),
                    encode(officer.getName()),
                    encode(officer.getContactNumber()),
                    encode(officer.getEmail()),
                    encode(officer.getPosition())
            );

            members.add(member);
        }

        return String.join(";", members);
    }

    private List<RescueOfficer> decodeMembers(String value)
            throws IOException {

        List<RescueOfficer> members = new ArrayList<>();

        if (value == null || value.isEmpty()) {
            return members;
        }

        String[] records = value.split(";", -1);

        for (String record : records) {

            try {

                String[] values = record.split("~", -1);

                if (values.length != 5) {
                    throw new IOException(
                            "Invalid rescue officer record."
                    );
                }

                RescueOfficer officer = new RescueOfficer(
                        decode(values[0]),
                        decode(values[1]),
                        decode(values[2]),
                        decode(values[3]),
                        decode(values[4])
                );

                members.add(officer);

            } catch (IllegalArgumentException e) {

                throw new IOException(
                        "Invalid rescue officer data.", e
                );
            }
        }

        return members;
    }

    // =====================================================
    // REFERENCE MEMBER METHODS
    // =====================================================

    private String encodeMemberReferences(
            List<RescueOfficer> officers
    ) {

        List<String> ids = new ArrayList<>();

        for (RescueOfficer officer : officers) {
            ids.add(encode(officer.getPersonId()));
        }

        return String.join(";", ids);
    }

    /*
     * Supports both:
     * 1. Legacy complete officer records.
     * 2. Current Base64-encoded officer IDs.
     */
    private List<RescueOfficer> decodeMemberReferences(
            String value,
            List<? extends Person> people
    ) throws IOException {

        Map<String, RescueOfficer> officerMap = new HashMap<>();

        if (people != null) {

            for (Person person : people) {

                if (person instanceof RescueOfficer officer) {

                    String key = officer.getPersonId()
                            .toLowerCase(Locale.ROOT);

                    if (officerMap.putIfAbsent(key, officer) != null) {

                        throw new IOException(
                                "Duplicate officer ID: "
                                        + officer.getPersonId()
                        );
                    }
                }
            }
        }

        List<RescueOfficer> members = new ArrayList<>();

        if (value == null || value.isEmpty()) {
            return members;
        }

        // Legacy format contains ~ separators.
        if (value.contains("~")) {

            List<RescueOfficer> legacyMembers =
                    decodeMembers(value);

            for (RescueOfficer legacy : legacyMembers) {

                String key = legacy.getPersonId()
                        .toLowerCase(Locale.ROOT);

                RescueOfficer existing = officerMap.get(key);

                members.add(
                        existing != null ? existing : legacy
                );
            }

            return members;
        }

        // Current format contains encoded officer IDs.
        Set<String> uniqueIds = new HashSet<>();

        for (String encodedId : value.split(";", -1)) {

            String officerId = decode(encodedId);

            String key = officerId.toLowerCase(Locale.ROOT);

            if (!uniqueIds.add(key)) {

                throw new IOException(
                        "Duplicate officer reference: " + officerId
                );
            }

            RescueOfficer officer = officerMap.get(key);

            if (officer == null) {

                throw new IOException(
                        "Unknown officer ID: " + officerId
                );
            }

            members.add(officer);
        }

        return members;
    }

    // =====================================================
    // LEGACY SAVE METHOD
    // =====================================================

    public void saveTeams(
            List<RescueTeam> teams,
            Path filePath
    ) throws IOException {

        List<String[]> rows = new ArrayList<>();

        rows.add(HEADERS);

        for (RescueTeam team : teams) {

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
                            team.getMaxSimultaneousIncidents()
                    ),
                    encodeStringList(team.getSupportedCategories()),
                    encodeStringList(team.getSkills()),
                    encodeMembers(team.getMembers()),
                    String.join(";", equipmentItems)
            };

            rows.add(row);
        }

        CsvUtil.writeCsv(filePath, rows);
    }

    // =====================================================
    // LEGACY LOAD METHOD
    // =====================================================

    public List<RescueTeam> loadTeams(Path filePath)
            throws IOException {

        List<String[]> rows = CsvUtil.readCsv(filePath);

        List<RescueTeam> teams = new ArrayList<>();

        if (rows.isEmpty()) {
            return teams;
        }

        if (!Arrays.equals(rows.get(0), HEADERS)) {
            throw new IOException("Invalid team CSV headers.");
        }

        for (int i = 1; i < rows.size(); i++) {

            String[] row = rows.get(i);

            if (row.length != HEADERS.length) {

                throw new IOException(
                        "Invalid team CSV record at row " + (i + 1)
                );
            }

            try {

                List<RescueOfficer> members =
                        decodeMembers(row[6]);

                List<Equipment> equipmentItems =
                        new ArrayList<>();

                if (!row[7].isEmpty()) {

                    String[] records = row[7].split(";", -1);

                    for (String record : records) {

                        String[] values = record.split("~", -1);

                        if (values.length != 5) {

                            throw new IOException(
                                    "Invalid equipment record."
                            );
                        }

                        Equipment equipment = new Equipment(
                                decode(values[0]),
                                decode(values[1]),
                                decode(values[2]),
                                decode(values[3]),
                                Boolean.parseBoolean(
                                        decode(values[4])
                                )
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

            } catch (IllegalArgumentException e) {

                throw new IOException(
                        "Invalid team data at row " + (i + 1)
                                + ": " + e.getMessage(),
                        e
                );
            }
        }

        return teams;
    }

    // =====================================================
    // REFERENCE SAVE METHOD
    // =====================================================

    public void saveTeamsWithEquipmentReferences(
            List<RescueTeam> teams,
            Path filePath
    ) throws IOException {

        if (teams == null) {

            throw new IllegalArgumentException(
                    "Team list cannot be null."
            );
        }

        List<String[]> rows = new ArrayList<>();

        rows.add(HEADERS);

        for (RescueTeam team : teams) {

            List<String> equipmentIds = new ArrayList<>();

            for (Equipment equipment : team.getEquipment()) {
                equipmentIds.add(equipment.getEquipmentId());
            }

            String[] row = {
                    encode(team.getTeamId()),
                    encode(team.getTeamName()),
                    encode(team.getStatus().name()),
                    String.valueOf(
                            team.getMaxSimultaneousIncidents()
                    ),
                    encodeStringList(team.getSupportedCategories()),
                    encodeStringList(team.getSkills()),
                    encodeMembers(team.getMembers()),
                    encodeStringList(equipmentIds)
            };

            rows.add(row);
        }

        CsvUtil.writeCsv(filePath, rows);
    }

    // =====================================================
    // CURRENT REFERENCE SAVE METHOD
    // =====================================================

    public void saveTeamsWithReferences(
            List<RescueTeam> teams,
            Path filePath
    ) throws IOException {

        if (teams == null) {

            throw new IllegalArgumentException(
                    "Team list cannot be null."
            );
        }

        List<String[]> rows = new ArrayList<>();

        rows.add(HEADERS);

        Set<String> teamIds = new HashSet<>();

        for (RescueTeam team : teams) {

            if (team == null) {

                throw new IllegalArgumentException(
                        "Team cannot be null."
                );
            }

            String teamId = team.getTeamId()
                    .toLowerCase(Locale.ROOT);

            if (!teamIds.add(teamId)) {

                throw new IllegalArgumentException(
                        "Duplicate team ID: " + team.getTeamId()
                );
            }

            Set<String> officerIds = new HashSet<>();

            for (RescueOfficer officer : team.getMembers()) {

                if (officer == null
                        || officer.getPersonId() == null
                        || officer.getPersonId().isBlank()) {

                    throw new IllegalArgumentException(
                            "Invalid team officer reference."
                    );
                }

                String officerId = officer.getPersonId()
                        .toLowerCase(Locale.ROOT);

                if (!officerIds.add(officerId)) {

                    throw new IllegalArgumentException(
                            "Duplicate officer reference: "
                                    + officer.getPersonId()
                    );
                }
            }

            List<String> equipmentIds = new ArrayList<>();

            Set<String> uniqueEquipmentIds = new HashSet<>();

            for (Equipment equipment : team.getEquipment()) {

                if (equipment == null
                        || equipment.getEquipmentId() == null
                        || equipment.getEquipmentId().isBlank()) {

                    throw new IllegalArgumentException(
                            "Invalid equipment reference."
                    );
                }

                String equipmentId = equipment.getEquipmentId();

                if (!uniqueEquipmentIds.add(
                        equipmentId.toLowerCase(Locale.ROOT))) {

                    throw new IllegalArgumentException(
                            "Duplicate equipment reference: "
                                    + equipmentId
                    );
                }

                equipmentIds.add(equipmentId);
            }

            String[] row = {
                    encode(team.getTeamId()),
                    encode(team.getTeamName()),
                    encode(team.getStatus().name()),
                    String.valueOf(
                            team.getMaxSimultaneousIncidents()
                    ),
                    encodeStringList(team.getSupportedCategories()),
                    encodeStringList(team.getSkills()),
                    encodeMemberReferences(team.getMembers()),
                    encodeStringList(equipmentIds)
            };

            rows.add(row);
        }

        CsvUtil.writeCsv(filePath, rows);
    }

    // =====================================================
    // REFERENCE LOAD METHOD
    // =====================================================

    public List<RescueTeam> loadTeams(
            Path filePath,
            List<Equipment> allEquipment
    ) throws IOException {

        return loadTeamsWithReferences(
                filePath,
                allEquipment,
                null
        );
    }

    // =====================================================
    // REFERENCE LOAD WITH OFFICER AND EQUIPMENT RECORDS
    // =====================================================

    public List<RescueTeam> loadTeamsWithReferences(
            Path filePath,
            List<Equipment> allEquipment,
            List<? extends Person> people
    ) throws IOException {

        if (allEquipment == null) {

            throw new IllegalArgumentException(
                    "Equipment list cannot be null."
            );
        }

        List<String[]> rows = CsvUtil.readCsv(filePath);

        List<RescueTeam> teams = new ArrayList<>();

        if (rows.isEmpty()) {
            return teams;
        }

        if (!Arrays.equals(rows.get(0), HEADERS)) {

            throw new IOException(
                    "Invalid team CSV headers."
            );
        }

        // Build equipment lookup.
        Map<String, Equipment> equipmentMap = new HashMap<>();

        for (Equipment equipment : allEquipment) {

            if (equipment == null
                    || equipment.getEquipmentId() == null
                    || equipment.getEquipmentId().isBlank()) {

                throw new IOException(
                        "Equipment master list contains invalid data."
                );
            }

            String key = equipment.getEquipmentId()
                    .toLowerCase(Locale.ROOT);

            if (equipmentMap.putIfAbsent(key, equipment) != null) {

                throw new IOException(
                        "Duplicate equipment ID: "
                                + equipment.getEquipmentId()
                );
            }
        }

        Set<String> teamIds = new HashSet<>();

        for (int i = 1; i < rows.size(); i++) {

            String[] row = rows.get(i);

            if (row.length != HEADERS.length) {

                throw new IOException(
                        "Invalid team CSV record at row " + (i + 1)
                );
            }

            try {

                String teamId = decode(row[0]);

                if (!teamIds.add(
                        teamId.toLowerCase(Locale.ROOT))) {

                    throw new IOException(
                            "Duplicate team ID at row " + (i + 1)
                    );
                }

                List<RescueOfficer> members =
                        decodeMemberReferences(row[6], people);

                List<String> equipmentIds =
                        decodeStringList(row[7]);

                List<Equipment> teamEquipment =
                        new ArrayList<>();

                Set<String> referencedIds = new HashSet<>();

                for (String equipmentId : equipmentIds) {

                    String key = equipmentId.toLowerCase(Locale.ROOT);

                    if (!referencedIds.add(key)) {

                        throw new IOException(
                                "Duplicate equipment reference at row "
                                        + (i + 1) + ": " + equipmentId
                        );
                    }

                    Equipment equipment = equipmentMap.get(key);

                    if (equipment == null) {

                        throw new IOException(
                                "Unknown equipment ID at team CSV row "
                                        + (i + 1) + ": " + equipmentId
                        );
                    }

                    teamEquipment.add(equipment);
                }

                RescueTeam team = new RescueTeam(
                        teamId,
                        decode(row[1]),
                        members,
                        decodeStringList(row[4]),
                        decodeStringList(row[5]),
                        teamEquipment,
                        TeamStatus.fromString(decode(row[2])),
                        Integer.parseInt(row[3])
                );

                teams.add(team);

            } catch (IllegalArgumentException e) {

                throw new IOException(
                        "Invalid team data at row " + (i + 1)
                                + ": " + e.getMessage(),
                        e
                );
            }
        }

        return teams;
    }
}
