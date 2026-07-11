package org.example.users.entities;

import jakarta.persistence.*;
import org.example.agencies.entities.Agency;
import org.example.roles.entities.Role;
import org.example.users.enums.UserGender;

import java.time.LocalDate;

@Entity
@Table(name = "agency_admins")
@PrimaryKeyJoinColumn(name = "user_id")
public class AgencyAdmin extends User {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id", nullable = false)
    private Agency agency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    public AgencyAdmin() {
    }

    public AgencyAdmin(String firstName, String lastName, String passwordHash, String email, String phoneNumber,
                       LocalDate birthDate, UserGender gender, String profilePictureUrl,
                       String profilePictureFilename, String profilePictureContentType, Agency agency, Role role) {
        super(firstName, lastName, passwordHash, email, phoneNumber, birthDate, gender, profilePictureUrl,
                profilePictureFilename, profilePictureContentType);
        this.agency = agency;
        this.role = role;
    }

    public Agency getAgency() {
        return agency;
    }

    public void setAgency(Agency agency) {
        this.agency = agency;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
