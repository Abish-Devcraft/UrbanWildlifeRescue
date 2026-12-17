
package model;

import java.util.Set;

public class Animal {

    private static final Set<String> VALID_CATEGORIES = Set.of(
            "bird",
            "eagle",
            "parrot",
            "owl",
            "crow",
            "pigeon",
            "dog",
            "cat",
            "reptile",
            "snake",
            "lizard",
            "monkey",
            "elephant",
            "deer",
            "turtle",
            "mammal",
            "other"
    );

    private String animalId;
    private String animalCategory;
    private String condition;
    private String specialRequirements;

    public Animal(String animalId, String animalCategory,
                  String condition, String specialRequirements) {

        if (animalId == null || animalId.isBlank()) {
            throw new IllegalArgumentException(
                    "Animal ID cannot be empty.");
        }

        validateCategory(animalCategory);

        if (condition == null || condition.isBlank()) {
            throw new IllegalArgumentException(
                    "Animal condition cannot be empty.");
        }

        this.animalId = animalId.trim();
        this.animalCategory = animalCategory.trim();
        this.condition = condition.trim();
        this.specialRequirements =
                specialRequirements == null
                        ? "" : specialRequirements.trim();
    }

    private static void validateCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException(
                    "Animal category cannot be empty.");
        }

        if (!VALID_CATEGORIES.contains(category.trim().toLowerCase())) {
            throw new IllegalArgumentException(
                    "Invalid animal category: " + category
                            + ". Please enter a supported animal category.");
        }
    }

    public String getAnimalId() {
        return animalId;
    }

    public String getAnimalCategory() {
        return animalCategory;
    }

    public String getCondition() {
        return condition;
    }

    public String getSpecialRequirements() {
        return specialRequirements;
    }

    public void setAnimalCategory(String animalCategory) {
        validateCategory(animalCategory);
        this.animalCategory = animalCategory.trim();
    }

    public void setCondition(String condition) {
        if (condition == null || condition.isBlank()) {
            throw new IllegalArgumentException(
                    "Animal condition cannot be empty.");
        }
        this.condition = condition.trim();
    }

    public void setSpecialRequirements(String specialRequirements) {
        this.specialRequirements =
                specialRequirements == null
                        ? "" : specialRequirements.trim();
    }
}
