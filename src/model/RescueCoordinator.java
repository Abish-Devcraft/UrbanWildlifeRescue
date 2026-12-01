
package model;

public class RescueCoordinator extends Person {

    public RescueCoordinator(String personId, String name,
                             String contactNumber, String email) {

        super(personId, name, contactNumber, email);
    }


    @Override
    public String getRole() {
        return "Rescue Coordinator";
    }
}
