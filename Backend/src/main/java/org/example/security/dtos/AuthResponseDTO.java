package org.example.security.dtos;

import org.example.roles.enums.Permission;

import java.util.Set;

public class AuthResponseDTO {

    private String token;
    private String tokenType = "Bearer";

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String role;
    private String profilePictureUrl;
    private String profilePictureFilename;
    private String profilePictureContentType;

    private Long agencyId;
    private String agencyName;
    private Long clientId;
    private String clientName;
    private Long agencyAdminRoleId;
    private String agencyAdminRoleName;
    private Set<Permission> permissions;
    private Boolean clientSuperAdmin;
    private String clientType;

    public AuthResponseDTO() {
    }

    public AuthResponseDTO(String token,
                           Long userId,
                           String firstName,
                           String lastName,
                           String email,
                           String role,
                           String profilePictureUrl,
                           String profilePictureFilename,
                           String profilePictureContentType,
                           Long agencyId,
                           String agencyName,
                           Long clientId,
                           String clientName,
                           Long agencyAdminRoleId,
                           String agencyAdminRoleName,
                           Set<Permission> permissions,
                           Boolean clientSuperAdmin,
                           String clientType) {
        this.token = token;
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.profilePictureUrl = profilePictureUrl;
        this.profilePictureFilename = profilePictureFilename;
        this.profilePictureContentType = profilePictureContentType;
        this.agencyId = agencyId;
        this.agencyName = agencyName;
        this.clientId = clientId;
        this.clientName = clientName;
        this.agencyAdminRoleId = agencyAdminRoleId;
        this.agencyAdminRoleName = agencyAdminRoleName;
        this.permissions = permissions;
        this.clientSuperAdmin = clientSuperAdmin;
        this.clientType = clientType;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public String getProfilePictureFilename() {
        return profilePictureFilename;
    }

    public String getProfilePictureContentType() {
        return profilePictureContentType;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public String getAgencyName() {
        return agencyName;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public Long getAgencyAdminRoleId() {
        return agencyAdminRoleId;
    }

    public String getAgencyAdminRoleName() {
        return agencyAdminRoleName;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public Boolean getClientSuperAdmin() {
        return clientSuperAdmin;
    }

    public String getClientType() {
        return clientType;
    }
}