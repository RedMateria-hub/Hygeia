package org.example.users.dtos;

import org.example.users.enums.UserGender;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AgencyAdminDTO extends UserDTO {

    private Long agencyId;
    private String agencyName;
    private Long roleId;
    private String roleName;

    public AgencyAdminDTO() {
    }

    public AgencyAdminDTO(Long userId, String firstName, String lastName, String email, String phoneNumber,
                          LocalDate birthDate, UserGender gender, String profilePictureUrl,
                          String profilePictureFilename, String profilePictureContentType, boolean active,
                          LocalDateTime createdAt, LocalDateTime modifiedAt, Long agencyId, String agencyName, Long roleId, String roleName) {
        super(userId, firstName, lastName, email, phoneNumber, birthDate, gender, profilePictureUrl,
                profilePictureFilename, profilePictureContentType, active, createdAt, modifiedAt);
        this.agencyId = agencyId;
        this.agencyName = agencyName;
        this.roleId = roleId;
        this.roleName = roleName;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(Long agencyId) {
        this.agencyId = agencyId;
    }

    public String getAgencyName() {
        return agencyName;
    }

    public void setAgencyName(String agencyName) {
        this.agencyName = agencyName;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }
}
