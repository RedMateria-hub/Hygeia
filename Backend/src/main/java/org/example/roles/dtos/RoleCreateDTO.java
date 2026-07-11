package org.example.roles.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.roles.enums.Permission;

import java.util.Set;

public class RoleCreateDTO {
    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Agency ID is required")
    @Positive(message = "Agency ID must be positive")
    private Long agencyId;

    @NotNull(message = "Permissions are required")
    @NotEmpty(message = "At least one permission is required")
    private Set<Permission> permissions;

    public RoleCreateDTO() {
    }

    public RoleCreateDTO(String name, Long agencyId, Set<Permission> permissions) {
        this.name = name;
        this.agencyId = agencyId;
        this.permissions = permissions;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(Long agencyId) {
        this.agencyId = agencyId;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public void setPermissions(Set<Permission> permissions) {
        this.permissions = permissions;
    }
}
