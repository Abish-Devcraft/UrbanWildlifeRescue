
package model;

public class Animal {

    private String animalId;
    private String animalCategory;
    private String condition;
    private String specialRequirements;


    public Animal(String animalId, String animalCategory,
                  String condition, String specialRequirements) {

        this.animalId = animalId;
        this.animalCategory = animalCategory;
        this.condition = condition;
        this.specialRequirements = specialRequirements;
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
        this.animalCategory = animalCategory;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public void setSpecialRequirements(String specialRequirements) {
        this.specialRequirements = specialRequirements;
    }
}
