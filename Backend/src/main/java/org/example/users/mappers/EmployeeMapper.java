package org.example.users.mappers;

import org.example.users.dtos.EmployeeCreateDTO;
import org.example.users.dtos.EmployeeDTO;
import org.example.users.dtos.UserDTO;
import org.example.users.entities.Employee;
import org.springframework.stereotype.Component;

public class EmployeeMapper {

    private EmployeeMapper() {
        // Prevent instantiation
    }

    public static EmployeeDTO toDTO(Employee employee) {
        if (employee == null) {
            return null;
        }

        // Reuse base mapping
        UserDTO userDTO = UserMapper.toDTO(employee);

        EmployeeDTO dto = new EmployeeDTO();

        // Copy base fields
        dto.setUserId(userDTO.getUserId());
        dto.setFirstName(userDTO.getFirstName());
        dto.setLastName(userDTO.getLastName());
        dto.setEmail(userDTO.getEmail());
        dto.setPhoneNumber(userDTO.getPhoneNumber());
        dto.setBirthDate(userDTO.getBirthDate());
        dto.setGender(userDTO.getGender());
        dto.setProfilePictureFilename(userDTO.getProfilePictureFilename());
        dto.setProfilePictureContentType(userDTO.getProfilePictureContentType());
        dto.setProfilePictureUrl(userDTO.getProfilePictureUrl());
        dto.setActive(userDTO.isActive());
        dto.setCreatedAt(userDTO.getCreatedAt());
        dto.setModifiedAt(userDTO.getModifiedAt());

        // Employee-specific fields
        dto.setEmployeeType(employee.getEmployeeType());
        dto.setEmployeeStatus(employee.getEmployeeStatus());

        return dto;
    }

    public static Employee toEntity(EmployeeCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        Employee employee = new Employee();

        // Map base user fields
        UserMapper.mapCreateFields(dto, employee);

        // Employee-specific fields
        employee.setEmployeeType(dto.getEmployeeType());
        employee.setEmployeeStatus(dto.getEmployeeStatus());

        return employee;
    }

    public static void updateEntityFromDTO(EmployeeDTO dto, Employee employee) {
        if (dto == null || employee == null) {
            return;
        }

        // Update base fields
        UserMapper.updateEntityFromDTO(dto, employee);

        // Update employee-specific fields
        employee.setEmployeeType(dto.getEmployeeType());
        employee.setEmployeeStatus(dto.getEmployeeStatus());
    }
}