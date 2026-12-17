
package model;

public abstract class Person {

    private String personId;
    private String name;
    private String contactNumber;
    private String email;

    public Person(String personId, String name,
                  String contactNumber, String email) {

        validatePerson(personId, name, contactNumber, email);

        this.personId = personId.trim();
        this.name = name.trim();
        this.contactNumber = contactNumber.trim();
        this.email = email.trim();
    }

    private void validatePerson(String personId, String name,
                                String contactNumber, String email) {

        if (personId == null || personId.isBlank()) {
            throw new IllegalArgumentException(
                    "Person ID cannot be empty.");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Person name cannot be empty.");
        }

        if (contactNumber == null ||
                !contactNumber.trim().matches("\\+?[0-9]{9,15}")) {
            throw new IllegalArgumentException(
                    "Enter a valid contact number.");
        }

        if (email == null ||
                !email.trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException(
                    "Enter a valid email address.");
        }
    }

    public String getPersonId() {
        return personId;
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Person name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setContactNumber(String contactNumber) {
        if (contactNumber == null ||
                !contactNumber.trim().matches("\\+?[0-9]{9,15}")) {
            throw new IllegalArgumentException(
                    "Enter a valid contact number.");
        }
        this.contactNumber = contactNumber.trim();
    }

    public void setEmail(String email) {
        if (email == null ||
                !email.trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException(
                    "Enter a valid email address.");
        }
        this.email = email.trim();
    }

    public abstract String getRole();
}
