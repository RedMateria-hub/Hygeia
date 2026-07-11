package org.example.users.mappers;

import org.example.clients.entities.Client;
import org.example.users.dtos.ClientUserCreateDTO;
import org.example.users.dtos.ClientUserDTO;
import org.example.users.dtos.UserDTO;
import org.example.users.entities.ClientUser;

public class ClientUserMapper {

    private ClientUserMapper() {
        // Prevent instantiation
    }

    public static ClientUserDTO toDTO(ClientUser clientUser) {
        if (clientUser == null) {
            return null;
        }

        // Reuse base mapping
        UserDTO baseDto = UserMapper.toDTO(clientUser);

        ClientUserDTO dto = new ClientUserDTO();

        // Copy base fields
        dto.setUserId(baseDto.getUserId());
        dto.setFirstName(baseDto.getFirstName());
        dto.setLastName(baseDto.getLastName());
        dto.setEmail(baseDto.getEmail());
        dto.setPhoneNumber(baseDto.getPhoneNumber());
        dto.setBirthDate(baseDto.getBirthDate());
        dto.setGender(baseDto.getGender());
        dto.setProfilePictureFilename(baseDto.getProfilePictureFilename());
        dto.setProfilePictureContentType(baseDto.getProfilePictureContentType());
        dto.setProfilePictureUrl(baseDto.getProfilePictureUrl());
        dto.setActive(baseDto.isActive());
        dto.setCreatedAt(baseDto.getCreatedAt());
        dto.setModifiedAt(baseDto.getModifiedAt());

        // ClientUser-specific fields
        if (clientUser.getClient() != null) {
            dto.setClientId(clientUser.getClient().getClientId());
        }

        dto.setSuperAdmin(clientUser.isSuperAdmin());

        return dto;
    }

    public static ClientUser toEntity(ClientUserCreateDTO dto, Client client) {
        if (dto == null) {
            return null;
        }

        ClientUser entity = new ClientUser();

        // Reuse base mapping
        UserMapper.mapCreateFields(dto, entity);

        // Handle subclass fields
        entity.setClient(client);
        entity.setSuperAdmin(dto.isSuperAdmin());

        return entity;
    }

    public static void updateEntityFromDTO(ClientUserDTO dto, ClientUser entity, Client client) {
        if (dto == null || entity == null) {
            return;
        }

        // Reuse base update logic
        UserMapper.updateEntityFromDTO(dto, entity);

        // Update subclass fields
        if (client != null) {
            entity.setClient(client);
        }

        entity.setSuperAdmin(dto.isSuperAdmin());
    }
}