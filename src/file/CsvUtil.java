
package file;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvUtil {


    public static void writeCsv(
            Path filePath,
            List<String[]> rows) throws IOException {

        Path parent = filePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer =
                     Files.newBufferedWriter(filePath)) {

            for (String[] row : rows) {

                writer.write(convertToCsvRow(row));
                writer.newLine();
            }
        }
    }


    public static List<String[]> readCsv(
            Path filePath) throws IOException {

        List<String[]> rows = new ArrayList<>();

        try (BufferedReader reader =
                     Files.newBufferedReader(filePath)) {

            String line;

            while ((line = reader.readLine()) != null) {
                rows.add(parseCsvRow(line));
            }
        }

        return rows;
    }


    private static String convertToCsvRow(String[] values) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < values.length; i++) {

            if (i > 0) {
                result.append(",");
            }

            String value = values[i] == null ? "" : values[i];

            result.append("\"")
                    .append(value.replace("\"", "\"\""))
                    .append("\"");
        }

        return result.toString();
    }


    private static String[] parseCsvRow(String line) {

        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char character = line.charAt(i);

            if (character == '"') {

                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    current.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (character == ',' && !insideQuotes) {

                values.add(current.toString());
                current.setLength(0);

            } else {
                current.append(character);
            }
        }

        values.add(current.toString());

        return values.toArray(new String[0]);
    }
}