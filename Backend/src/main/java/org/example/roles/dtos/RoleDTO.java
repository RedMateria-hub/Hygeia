package org.example.roles.dtos;

import org.example.roles.enums.Permission;

import java.time.LocalDateTime;
import java.util.Set;

public class RoleDTO {
    private Long roleId;
    private String name;
    private Long agencyId;
    private Set<Permission> permissions;
    private boolean systemRole;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public RoleDTO() {
    }

    public RoleDTO(Long roleId, String name, Long agencyId, Set<Permission> permissions, boolean systemRole,
                   LocalDateTime createdAt, LocalDateTime modifiedAt) {
        this.roleId = roleId;
        this.name = name;
        this.agencyId = agencyId;
        this.permissions = permissions;
        this.systemRole = systemRole;
        this.createdAt = createdAt;
        this.modifiedAt = modifiedAt;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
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

    public boolean isSystemRole() {
        return systemRole;
    }

    public void setSystemRole(boolean systemRole) {
        this.systemRole = systemRole;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt;
    }

    public void setModifiedAt(LocalDateTime modifiedAt) {
        this.modifiedAt = modifiedAt;
    }
}
