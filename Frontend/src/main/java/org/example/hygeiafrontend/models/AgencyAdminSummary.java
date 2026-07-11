package org.example.hygeiafrontend.models;

public class AgencyAdminSummary {

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String profilePictureUrl;
    private String profilePictureFilename;
    private String profilePictureContentType;
    private String phoneNumber;
    private String birthDate;
    private String gender;
    private boolean active;
    private Long agencyId;
    private String agencyName;
    private Long roleId;
    private String roleName;

    public Long getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName == null ? "" : firstName;
    }

    public String getLastName() {
        return lastName == null ? "" : lastName;
    }

    public String getEmail() {
        return email == null ? "" : email;
    }

    public String getProfilePictureUrl() { return profilePictureUrl == null ? "" : profilePictureUrl; }
    public String getProfilePictureFilename() { return profilePictureFilename == null ? "" : profilePictureFilename; }
    public String getProfilePictureContentType() { return profilePictureContentType == null ? "" : profilePictureContentType; }

    public String getPhoneNumber() {
        return phoneNumber == null ? "" : phoneNumber;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getGender() {
        return gender;
    }

    public boolean isActive() {
        return active;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public String getAgencyName() {
        return agencyName == null ? "" : agencyName;
    }

    public Long getRoleId() {
        return roleId;
    }

    public String getRoleName() {
        return roleName == null ? "" : roleName;
    }

    public String getDisplayName() {
        String rolePart = !getRoleName().isBlank() ? "Role: " + getRoleName() : (roleId == null ? "No role" : "Role ID: " + roleId);
        String emailPart = getEmail().isBlank() ? "" : " - " + getEmail();
        return getFirstName() + " " + getLastName() + emailPart + " (" + rolePart + ")";
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
