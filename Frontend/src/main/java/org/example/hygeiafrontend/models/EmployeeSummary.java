package org.example.hygeiafrontend.models;

public class EmployeeSummary {

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String profilePictureUrl;
    private String profilePictureFilename;
    private String profilePictureContentType;
    private String phoneNumber;
    private String employeeType;
    private String employeeStatus;

    public Long getUserId() {
        return userId;
    }

    public String getFirstName() { return firstName == null ? "" : firstName; }
    public String getLastName() { return lastName == null ? "" : lastName; }
    public String getEmail() { return email == null ? "" : email; }
    public String getProfilePictureUrl() { return profilePictureUrl == null ? "" : profilePictureUrl; }
    public String getProfilePictureFilename() { return profilePictureFilename == null ? "" : profilePictureFilename; }
    public String getProfilePictureContentType() { return profilePictureContentType == null ? "" : profilePictureContentType; }

    public String getDisplayName() {
        String type = employeeType == null ? "Employee" : employeeType;
        String status = employeeStatus == null ? "" : " (" + employeeStatus + ")";
        String emailPart = email == null ? "" : " - " + email;

        return firstName + " " + lastName + " - " + type + status + emailPart;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}