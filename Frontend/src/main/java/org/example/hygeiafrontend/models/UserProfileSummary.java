package org.example.hygeiafrontend.models;

public class UserProfileSummary {
    private Long userId;
    private String firstName;
    private String lastName;
    private String profilePictureUrl;
    private String profilePictureFilename;
    private String profilePictureContentType;

    public Long getUserId() { return userId; }
    public String getFirstName() { return firstName == null ? "" : firstName; }
    public String getLastName() { return lastName == null ? "" : lastName; }
    public String getFullName() { return (getFirstName() + " " + getLastName()).trim(); }
    public String getProfilePictureUrl() { return profilePictureUrl == null ? "" : profilePictureUrl; }
    public String getProfilePictureFilename() { return profilePictureFilename == null ? "" : profilePictureFilename; }
    public String getProfilePictureContentType() { return profilePictureContentType == null ? "" : profilePictureContentType; }
}
