package org.example.users.mappers;

import org.example.users.dtos.UserCreateDTO;
import org.example.users.dtos.UserDTO;
import org.example.users.entities.User;
import org.springframework.stereotype.Component;

public class UserMapper {

    private UserMapper() {
        // Prevent instantiation
    }

    public static UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }

        UserDTO dto = new UserDTO();

        dto.setUserId(user.getUserId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setBirthDate(user.getBirthDate());
        dto.setGender(user.getGender());
        dto.setProfilePictureContentType(user.getProfilePictureContentType());
        dto.setProfilePictureUrl(user.getProfilePictureUrl());
        dto.setProfilePictureFilename(user.getProfilePictureFilename());
        dto.setActive(user.isActive());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setModifiedAt(user.getModifiedAt());

        return dto;
    }

    /**
     * Maps fields from a UserCreateDTO into an existing User entity.
     * Used by subclasses (Employee, ClientUser, etc.).
     */
    public static void mapCreateFields(UserCreateDTO dto, User user) {
        if (dto == null || user == null) {
            return;
        }

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setBirthDate(dto.getBirthDate());
        user.setGender(dto.getGender());
    }

    /**
     * Updates mutable user fields from DTO.
     * Useful for update operations.
     */
    public static void updateEntityFromDTO(UserDTO dto, User user) {
        if (dto == null || user == null) {
            return;
        }

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setBirthDate(dto.getBirthDate());
        user.setGender(dto.getGender());
        user.setProfilePictureContentType(dto.getProfilePictureContentType());
        user.setProfilePictureUrl(dto.getProfilePictureUrl());
        user.setProfilePictureFilename(dto.getProfilePictureFilename());
        user.setActive(dto.isActive());
    }
}
