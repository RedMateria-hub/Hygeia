package org.example.users.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.users.enums.UserGender;

import java.time.LocalDate;

public class ClientUserCreateDTO extends UserCreateDTO {

    @NotNull(message = "Employee ID is required")
    @Positive(message = "Employee ID must be positive")
    private Long clientId;
    private boolean superAdmin;

    public ClientUserCreateDTO() {
        super();
    }

    public ClientUserCreateDTO(String firstName, String lastName, String password, String email, String phoneNumber,
                               LocalDate birthDate, UserGender gender, Long clientId, boolean superAdmin) {
        super(firstName, lastName, password, email, phoneNumber, birthDate, gender);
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
