package org.example.users.dtos;

import jakarta.validation.constraints.NotBlank;
import org.example.users.enums.EmployeeStatus;
import org.example.users.enums.EmployeeType;
import org.example.users.enums.UserGender;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class EmployeeDTO extends UserDTO {
    private EmployeeType employeeType;
    private EmployeeStatus employeeStatus;

    public EmployeeDTO() {}

    public EmployeeDTO(Long userId, String firstName, String lastName, String email, String phoneNumber,
                       LocalDate birthDate, UserGender gender, String profilePictureUrl,
                       String profilePictureFilename, String profilePictureContentType, boolean active,
                       LocalDateTime createdAt, LocalDateTime modifiedAt, EmployeeType employeeType,
                       EmployeeStatus employeeStatus) {
        super(userId, firstName, lastName, email, phoneNumber, birthDate, gender, profilePictureUrl,
                profilePictureFilename, profilePictureContentType, active, createdAt, modifiedAt);
        this.employeeType = employeeType;
        this.employeeStatus = employeeStatus;
    }

    public EmployeeType getEmployeeType() {
        return employeeType;
    }

    public void setEmployeeType(EmployeeType employeeType) {
        this.employeeType = employeeType;
    }

    public EmployeeStatus getEmployeeStatus() {
        return employeeStatus;
    }

    public void setEmployeeStatus(EmployeeStatus employeeStatus) {
        this.employeeStatus = employeeStatus;
    }
}
