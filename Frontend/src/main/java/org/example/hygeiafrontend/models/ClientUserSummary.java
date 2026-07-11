package org.example.hygeiafrontend.models;

public class ClientUserSummary {

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String profilePictureUrl;
    private String profilePictureFilename;
    private String profilePictureContentType;
    private boolean superAdmin;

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
        String label = superAdmin ? "Super Admin" : "Client User";
        return firstName + " " + lastName + " - " + label;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}