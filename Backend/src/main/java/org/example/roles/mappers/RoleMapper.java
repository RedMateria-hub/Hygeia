package org.example.roles.mappers;

import org.example.agencies.entities.Agency;
import org.example.roles.dtos.RoleCreateDTO;
import org.example.roles.dtos.RoleDTO;
import org.example.roles.entities.Role;

import java.util.HashSet;

public class RoleMapper {

    private RoleMapper() {
    }

    public static RoleDTO toDTO(Role role) {
        if (role == null) {
            return null;
        }

        RoleDTO dto = new RoleDTO();
        dto.setRoleId(role.getRoleId());
        dto.setName(role.getName());

        if (role.getAgency() != null) {
            dto.setAgencyId(role.getAgency().getAgencyId());
        }

        dto.setPermissions(role.getPermissions() != null
                ? new HashSet<>(role.getPermissions())
                : new HashSet<>());

        dto.setSystemRole(role.isSystemRole());
        dto.setCreatedAt(role.getCreatedAt());
        dto.setModifiedAt(role.getModifiedAt());

        return dto;
    }

    public static void mapCreateFields(RoleCreateDTO dto, Role role, Agency agency) {
        if (dto == null || role == null) {
            return;
        }

        role.setName(dto.getName());
        role.setAgency(agency);
        role.setPermissions(dto.getPermissions() != null
                ? new HashSet<>(dto.getPermissions())
                : new HashSet<>());
    }
}
