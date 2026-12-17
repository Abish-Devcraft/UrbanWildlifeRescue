package model;

public class Animal {

    private String animalId;
    private String animalCategory;
    private String condition;
    private String specialRequirements;

    public Animal(String animalId, String animalCategory,
                  String condition, String specialRequirements) {

        if (animalId == null || animalId.isBlank()) {
            throw new IllegalArgumentException("Animal ID cannot be empty.");
        }
        if (animalCategory == null || animalCategory.isBlank()) {
            throw new IllegalArgumentException("Animal category cannot be empty.");
        }
        if (condition == null || condition.isBlank()) {
            throw new IllegalArgumentException("Animal condition cannot be empty.");
        }

        this.animalId = animalId.trim();
        this.animalCategory = animalCategory.trim();
        this.condition = condition.trim();
        this.specialRequirements =
                specialRequirements == null ? "" : specialRequirements.trim();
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
        if (animalCategory == null || animalCategory.isBlank()) {
            throw new IllegalArgumentException("Animal category cannot be empty.");
        }
        this.animalCategory = animalCategory.trim();
    }

    public void setCondition(String condition) {
        if (condition == null || condition.isBlank()) {
            throw new IllegalArgumentException("Animal condition cannot be empty.");
        }
        this.condition = condition.trim();
    }

    public void setSpecialRequirements(String specialRequirements) {
        this.specialRequirements =
                specialRequirements == null ? "" : specialRequirements.trim();
    }
}