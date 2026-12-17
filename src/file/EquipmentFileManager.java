
package file;

import model.Equipment;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EquipmentFileManager {

    private static final String[] HEADERS = {
            "equipmentId",
            "equipmentName",
            "equipmentCategory",
            "condition",
            "available"
    };

    public void saveEquipment(List<Equipment> equipmentList,
                              Path filePath) throws IOException {

        if (equipmentList == null) {
            throw new IllegalArgumentException(
                    "Equipment list cannot be null.");
        }

        List<String[]> rows = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        rows.add(HEADERS);

        for (Equipment equipment : equipmentList) {

            if (equipment == null) {
                throw new IllegalArgumentException(
                        "Equipment cannot be null.");
            }

            String id = equipment.getEquipmentId();

            if (id == null || !ids.add(id.toLowerCase())) {
                throw new IllegalArgumentException(
                        "Invalid or duplicate equipment ID: " + id);
            }

            rows.add(new String[]{
                    equipment.getEquipmentId(),
                    equipment.getEquipmentName(),
                    equipment.getEquipmentCategory(),
                    equipment.getCondition(),
                    String.valueOf(equipment.isAvailable())
            });
        }

        CsvUtil.writeCsv(filePath, rows);
    }

    public List<Equipment> loadEquipment(Path filePath)
            throws IOException {

        List<String[]> rows = CsvUtil.readCsv(filePath);
        List<Equipment> equipmentList = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        if (rows.isEmpty()) {
            throw new IOException("Equipment CSV is empty.");
        }

        if (!java.util.Arrays.equals(rows.get(0), HEADERS)) {
            throw new IOException("Invalid equipment CSV headers.");
        }

        for (int i = 1; i < rows.size(); i++) {

            String[] row = rows.get(i);

            if (row.length != HEADERS.length) {
                throw new IOException(
                        "Invalid equipment CSV row: " + (i + 1));
            }

            try {
                String id = row[0];

                if (!ids.add(id.toLowerCase())) {
                    throw new IOException(
                            "Duplicate equipment ID at row " + (i + 1));
                }

                if (!row[4].equalsIgnoreCase("true")
                        && !row[4].equalsIgnoreCase("false")) {
                    throw new IllegalArgumentException(
                            "Availability must be true or false.");
                }

                Equipment equipment = new Equipment(
                        row[0],
                        row[1],
                        row[2],
                        row[3],
                        Boolean.parseBoolean(row[4])
                );

                equipmentList.add(equipment);

            } catch (IllegalArgumentException e) {
                throw new IOException(
                        "Invalid equipment data at row " + (i + 1)
                                + ": " + e.getMessage(), e);
            }
        }

        return equipmentList;
    }
}
