
package model;

public class Reporter extends Person {


    private String reporterType;


    public Reporter(String personId, String name,
                    String contactNumber, String email,
                    String reporterType) {

        super(personId, name, contactNumber, email);
        this.reporterType = reporterType;
    }


    public String getReporterType() {
        return reporterType;
    }


    public void setReporterType(String reporterType) {
        this.reporterType = reporterType;
    }


    @Override
    public String getRole() {
        return "Reporter";
    }
}
