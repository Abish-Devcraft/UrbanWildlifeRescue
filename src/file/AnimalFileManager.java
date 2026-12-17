
package file;

import model.Animal;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AnimalFileManager {

    private static final String[] HEADERS = {
            "animalId",
            "animalCategory",
            "condition",
            "specialRequirements"
    };

    public void saveAnimals(List<Animal> animals,
                            Path filePath) throws IOException {

        if (animals == null) {
            throw new IllegalArgumentException("Animal list cannot be null.");
        }

        List<String[]> rows = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        rows.add(HEADERS);

        for (Animal animal : animals) {

            if (animal == null) {
                throw new IllegalArgumentException("Animal cannot be null.");
            }

            if (!ids.add(animal.getAnimalId().toLowerCase())) {
                throw new IllegalArgumentException(
                        "Duplicate animal ID: " + animal.getAnimalId());
            }

            rows.add(new String[]{
                    animal.getAnimalId(),
                    animal.getAnimalCategory(),
                    animal.getCondition(),
                    animal.getSpecialRequirements()
            });
        }

        CsvUtil.writeCsv(filePath, rows);
    }

    public List<Animal> loadAnimals(Path filePath) throws IOException {

        List<String[]> rows = CsvUtil.readCsv(filePath);
        List<Animal> animals = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        if (rows.isEmpty()) {
            throw new IOException("Animal CSV is empty.");
        }

        if (!java.util.Arrays.equals(rows.get(0), HEADERS)) {
            throw new IOException("Invalid animal CSV headers.");
        }

        for (int i = 1; i < rows.size(); i++) {

            String[] row = rows.get(i);

            if (row.length != HEADERS.length) {
                throw new IOException(
                        "Invalid animal CSV row: " + (i + 1));
            }

            try {
                Animal animal = new Animal(
                        row[0],
                        row[1],
                        row[2],
                        row[3]
                );

                if (!ids.add(animal.getAnimalId().toLowerCase())) {
                    throw new IOException(
                            "Duplicate animal ID at row " + (i + 1));
                }

                animals.add(animal);

            } catch (IllegalArgumentException e) {
                throw new IOException(
                        "Invalid animal data at row " + (i + 1)
                                + ": " + e.getMessage(), e);
            }
        }

        return animals;
    }
}
