package org.example.users.entities;

import jakarta.persistence.*;
import org.example.clients.entities.Client;
import org.example.users.enums.UserGender;

import java.time.LocalDate;

@Entity
@Table(name = "client_users")
@PrimaryKeyJoinColumn(name = "user_id")
public class ClientUser extends User {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "super_admin")
    private boolean superAdmin;

    public ClientUser() {
    }

    public ClientUser(String firstName, String lastName, String passwordHash, String email, String phoneNumber,
                      LocalDate birthDate, UserGender gender, String profilePictureUrl,
                      String profilePictureFilename, String profilePictureContentType, Client client,
                      boolean superAdmin) {
        super(firstName, lastName, passwordHash, email, phoneNumber, birthDate, gender, profilePictureUrl,
                profilePictureFilename, profilePictureContentType);
        this.client = client;
        this.superAdmin = superAdmin;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public boolean isSuperAdmin() {
        return superAdmin;
    }

    public void setSuperAdmin(boolean superAdmin) {
        this.superAdmin = superAdmin;
    }
}
