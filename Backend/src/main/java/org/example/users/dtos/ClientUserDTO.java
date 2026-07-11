package org.example.users.dtos;

import org.example.users.enums.UserGender;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ClientUserDTO extends UserDTO {

    private Long clientId;
    private boolean superAdmin;

    public ClientUserDTO() {
    }

    public ClientUserDTO(Long userId, String firstName, String lastName, String email, String phoneNumber,
                         LocalDate birthDate, UserGender gender, String profilePictureUrl,
                         String profilePictureFilename, String profilePictureContentType, boolean active,
                         LocalDateTime createdAt, LocalDateTime modifiedAt, Long clientId, boolean superAdmin) {
        super(userId, firstName, lastName, email, phoneNumber, birthDate, gender, profilePictureUrl,
                profilePictureFilename, profilePictureContentType, active, createdAt, modifiedAt);
        this.clientId = clientId;
        this.superAdmin = superAdmin;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public boolean isSuperAdmin() {
        return superAdmin;
    }

    public void setSuperAdmin(boolean superAdmin) {
        this.superAdmin = superAdmin;
    }
}
