package org.example.hygeiafrontend.models;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

public class RoleSummary {
    private Long roleId;
    private String name;
    private Long agencyId;
    private Set<String> permissions;
    private boolean systemRole;

    public Long getRoleId() {
        return roleId;
    }

    public String getName() {
        return name;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public Set<String> getPermissions() {
        return permissions == null ? Collections.emptySet() : permissions;
    }

    public boolean isSystemRole() {
        return systemRole;
    }

    public String getPermissionsText() {
        if (getPermissions().isEmpty()) {
            return "No permissions";
        }
        return getPermissions().stream().sorted().collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        String suffix = systemRole ? " (system)" : "";
        return name + suffix;
    }
}
