
package model;

public class Equipment {

    private String equipmentId;
    private String equipmentName;
    private String equipmentCategory;
    private String condition;
    private boolean available;


    public Equipment(String equipmentId, String equipmentName,
                     String equipmentCategory, String condition,
                     boolean available) {

        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.equipmentCategory = equipmentCategory;
        this.condition = condition;
        this.available = available;
    }


    public String getEquipmentId() {
        return equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public String getEquipmentCategory() {
        return equipmentCategory;
    }

    public String getCondition() {
        return condition;
    }

    public boolean isAvailable() {
        return available;
    }


    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public void setEquipmentCategory(String equipmentCategory) {
        this.equipmentCategory = equipmentCategory;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
