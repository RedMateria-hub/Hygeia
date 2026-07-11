package org.example.users.mappers;

import org.example.agencies.entities.Agency;
import org.example.roles.entities.Role;
import org.example.users.dtos.AgencyAdminCreateDTO;
import org.example.users.dtos.AgencyAdminDTO;
import org.example.users.dtos.UserDTO;
import org.example.users.entities.AgencyAdmin;
import org.springframework.stereotype.Component;

public class AgencyAdminMapper {

    private AgencyAdminMapper() {
        // Prevent instantiation
    }

    public static AgencyAdminDTO toDTO(AgencyAdmin agencyAdmin) {
        if (agencyAdmin == null) {
            return null;
        }

        AgencyAdminDTO dto = new AgencyAdminDTO();

        // Map base User fields
        UserDTO userDTO = UserMapper.toDTO(agencyAdmin);
        dto.setUserId(userDTO.getUserId());
        dto.setFirstName(userDTO.getFirstName());
        dto.setLastName(userDTO.getLastName());
        dto.setEmail(userDTO.getEmail());
        dto.setPhoneNumber(userDTO.getPhoneNumber());
        dto.setBirthDate(userDTO.getBirthDate());
        dto.setGender(userDTO.getGender());
        dto.setProfilePictureContentType(userDTO.getProfilePictureContentType());
        dto.setProfilePictureUrl(userDTO.getProfilePictureUrl());
        dto.setProfilePictureFilename(userDTO.getProfilePictureFilename());
        dto.setActive(userDTO.isActive());
        dto.setCreatedAt(userDTO.getCreatedAt());
        dto.setModifiedAt(userDTO.getModifiedAt());

        // Map AgencyAdmin-specific fields
        if (agencyAdmin.getAgency() != null) {
            dto.setAgencyId(agencyAdmin.getAgency().getAgencyId());
            dto.setAgencyName(agencyAdmin.getAgency().getName());
        }

        if (agencyAdmin.getRole() != null) {
            dto.setRoleId(agencyAdmin.getRole().getRoleId());
            dto.setRoleName(agencyAdmin.getRole().getName());
        }

        return dto;
    }

    public static AgencyAdmin toEntity(AgencyAdminCreateDTO dto, Agency agency, Role role) {
        if (dto == null) {
            return null;
        }

        AgencyAdmin entity = new AgencyAdmin();
        UserMapper.mapCreateFields(dto, entity);

        entity.setAgency(agency);
        entity.setRole(role);

        return entity;
    }

    public static void updateEntityFromDTO(AgencyAdminDTO dto, AgencyAdmin entity, Agency agency, Role role) {
        if (dto == null || entity == null) {
            return;
        }

        UserMapper.updateEntityFromDTO(dto, entity);

        if (agency != null) {
            entity.setAgency(agency);
        }

        if (role != null) {
            entity.setRole(role);
        }
    }
}
