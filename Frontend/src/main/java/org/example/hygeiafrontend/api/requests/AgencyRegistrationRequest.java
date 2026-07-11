package org.example.hygeiafrontend.api.requests;

import java.time.LocalDate;

public class AgencyRegistrationRequest {

    private final String agencyName;
    private final String domainName;

    private final String firstName;
    private final String lastName;
    private final String password;
    private final String email;
    private final String phoneNumber;
    private final LocalDate birthDate;
    private final String gender;

    public AgencyRegistrationRequest(
            String agencyName,
            String domainName,
            String firstName,
            String lastName,
            String password,
            String email,
            String phoneNumber,
            LocalDate birthDate,
            String gender
    ) {
        this.agencyName = agencyName;
        this.domainName = domainName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.birthDate = birthDate;
        this.gender = gender;
    }

    public String getAgencyName() {
        return agencyName;
    }

    public String getDomainName() {
        return domainName;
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
}