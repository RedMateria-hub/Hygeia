package org.example.users.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.users.enums.UserGender;

import java.time.LocalDate;

public class AgencyAdminCreateDTO extends UserCreateDTO {

    @NotNull(message = "Agency ID is required")
    @Positive(message = "Agency ID must be positive")
    private Long agencyId;

    @Positive(message = "Role ID must be positive")
    private Long roleId;

    public AgencyAdminCreateDTO() {
    }

    public AgencyAdminCreateDTO(String firstName, String lastName, String password, String email, String phoneNumber,
                                LocalDate birthDate, UserGender gender, Long agencyId, Long roleId) {
        super(firstName, lastName, password, email, phoneNumber, birthDate, gender);
        this.agencyId = agencyId;
        this.roleId = roleId;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(Long agencyId) {
        this.agencyId = agencyId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }
}
