
package model;

public class RescueOfficer extends Person {


    private String position;


    public RescueOfficer(String personId, String name,
                         String contactNumber, String email,
                         String position) {

        super(personId, name, contactNumber, email);
        this.position = position;
    }


    public String getPosition() {
        return position;
    }


    public void setPosition(String position) {
        this.position = position;
    }


    @Override
    public String getRole() {
        return "Rescue Officer";
    }
}
