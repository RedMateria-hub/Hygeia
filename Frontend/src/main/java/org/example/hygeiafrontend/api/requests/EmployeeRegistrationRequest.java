package org.example.hygeiafrontend.api.requests;

import java.time.LocalDate;

public class EmployeeRegistrationRequest {

    private final String firstName;
    private final String lastName;
    private final String password;
    private final String email;
    private final String phoneNumber;
    private final LocalDate birthDate;
    private final String gender;
    private final String employeeType;

    public EmployeeRegistrationRequest(
            String firstName,
            String lastName,
            String password,
            String email,
            String phoneNumber,
            LocalDate birthDate,
            String gender,
            String employeeType
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.birthDate = birthDate;
        this.gender = gender;
        this.employeeType = employeeType;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getGender() {
        return gender;
    }

    public String getEmployeeType() {
        return employeeType;
    }
}