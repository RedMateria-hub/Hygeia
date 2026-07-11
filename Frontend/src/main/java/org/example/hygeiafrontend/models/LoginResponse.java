package org.example.hygeiafrontend.models;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.Set;

public class LoginResponse {

    private String token;
    private String tokenType;

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String profilePictureUrl;
    private String profilePictureFilename;
    private String profilePictureContentType;

    private String role;

    private Long agencyId;
    private String agencyName;
    private Long clientId;
    private String clientName;

    private Long agencyAdminRoleId;
    private String agencyAdminRoleName;
    private Set<String> permissions;
    @SerializedName(value = "clientSuperAdmin", alternate = {"client_super_admin", "isClientSuperAdmin"})
    private Boolean clientSuperAdmin;
    // Backward-compatible fallback in case the backend sends the field as superAdmin.
    @SerializedName(value = "superAdmin", alternate = {"super_admin", "isSuperAdmin"})
    private Boolean superAdmin;
    @SerializedName(value = "clientType", alternate = {"client_type", "type", "clientClass", "client_class"})
    private String clientType;

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType == null ? "Bearer" : tokenType;
    }

    public String getAuthorizationHeader() {
        return getTokenType() + " " + token;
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

    public String getProfilePictureUrl() {
        return profilePictureUrl == null ? "" : profilePictureUrl;
    }

    public String getProfilePictureFilename() {
        return profilePictureFilename == null ? "" : profilePictureFilename;
    }

    public String getProfilePictureContentType() {
        return profilePictureContentType == null ? "" : profilePictureContentType;
    }

    public String getRole() {
        return role;
    }

    public String getUserType() {
        return role;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public String getAgencyName() {
        return agencyName == null ? "" : agencyName;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getClientName() {
        return clientName == null ? "" : clientName;
    }

    public Long getAgencyAdminRoleId() {
        return agencyAdminRoleId;
    }

    public String getAgencyAdminRoleName() {
        return agencyAdminRoleName;
    }

    public Set<String> getPermissions() {
        return permissions == null ? Collections.emptySet() : permissions;
    }

    public boolean isClientSuperAdmin() {
        return Boolean.TRUE.equals(clientSuperAdmin) || Boolean.TRUE.equals(superAdmin);
    }

    public String getClientType() {
        return clientType;
    }

    public boolean isCompanyClient() {
        if (clientType == null || clientType.trim().isEmpty()) {
            return false;
        }

        String normalizedClientType = clientType.trim()
                .toUpperCase()
                .replace("-", "_")
                .replace(" ", "_");

        return "COMPANY".equals(normalizedClientType)
                || "COMPANY_CLIENT".equals(normalizedClientType)
                || "COMPANYCLIENT".equals(normalizedClientType);
    }

    public boolean isIndividualClient() {
        if (clientType == null || clientType.trim().isEmpty()) {
            return false;
        }

        String normalizedClientType = clientType.trim()
                .toUpperCase()
                .replace("-", "_")
                .replace(" ", "_");

        return "INDIVIDUAL".equals(normalizedClientType)
                || "INDIVIDUAL_CLIENT".equals(normalizedClientType)
                || "INDIVIDUALCLIENT".equals(normalizedClientType);
    }

    public boolean isCompanyClientSuperAdmin() {
        return isClientUser() && isCompanyClient() && isClientSuperAdmin();
    }

    public boolean canOpenCompanyUsersTab() {
        // Show this tab to client super admins unless the backend explicitly says
        // they belong to an individual client. This keeps company clients working
        // even if the backend sends clientType as COMPANY_CLIENT, CompanyClient,
        // or temporarily omits the field in an older response.
        return isClientUser() && isClientSuperAdmin() && !isIndividualClient();
    }

    public boolean hasPermission(String permission) {
        return getPermissions().contains(permission);
    }

    public boolean hasAnyPermission(String... requestedPermissions) {
        for (String permission : requestedPermissions) {
            if (hasPermission(permission)) {
                return true;
            }
        }
        return false;
    }

    public String getFullName() {
        String safeFirstName = firstName == null ? "" : firstName;
        String safeLastName = lastName == null ? "" : lastName;
        return (safeFirstName + " " + safeLastName).trim();
    }

    public boolean isAgencyAdmin() {
        return "AGENCY_ADMIN".equals(role);
    }

    public boolean isClientUser() {
        return "CLIENT".equals(role) || "CLIENT_USER".equals(role);
    }

    public boolean isEmployee() {
        return "EMPLOYEE".equals(role);
    }
}
