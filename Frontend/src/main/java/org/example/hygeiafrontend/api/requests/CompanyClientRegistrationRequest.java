package org.example.hygeiafrontend.api.requests;

import java.time.LocalDate;
import java.util.List;

public class CompanyClientRegistrationRequest {

    private final String companyName;
    private final List<String> addresses;

    private final String firstName;
    private final String lastName;
    private final String password;
    private final String email;
    private final String phoneNumber;
    private final LocalDate birthDate;
    private final String gender;

    public CompanyClientRegistrationRequest(
            String companyName,
            List<String> addresses,
            String firstName,
            String lastName,
            String password,
            String email,
            String phoneNumber,
            LocalDate birthDate,
            String gender
    ) {
        this.companyName = companyName;
        this.addresses = addresses;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.birthDate = birthDate;
        this.gender = gender;
    }

    public String getCompanyName() {
        return companyName;
    }

    public List<String> getAddresses() {
        return addresses;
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