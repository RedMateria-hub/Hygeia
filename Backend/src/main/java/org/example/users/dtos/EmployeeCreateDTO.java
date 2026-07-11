package org.example.users.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.users.enums.EmployeeStatus;
import org.example.users.enums.EmployeeType;
import org.example.users.enums.UserGender;

import java.time.LocalDate;

public class EmployeeCreateDTO extends UserCreateDTO {
    @NotNull(message = "Employee type can't be null")
    private EmployeeType employeeType;

    @NotNull(message = "Employee status can't be null")
    private EmployeeStatus employeeStatus;

    public EmployeeCreateDTO() {
    }

    public EmployeeCreateDTO(String firstName, String lastName, String password, String email, String phoneNumber,
                             LocalDate birthDate, UserGender gender, EmployeeType employeeType,
                             EmployeeStatus employeeStatus) {
        super(firstName, lastName, password, email, phoneNumber, birthDate, gender);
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
