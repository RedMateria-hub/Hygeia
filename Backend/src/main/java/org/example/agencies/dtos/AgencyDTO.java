package org.example.agencies.dtos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class AgencyDTO {

    private Long agencyId;
    private String name;
    private String domainName;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public AgencyDTO() {
    }

    public AgencyDTO(Long agencyId, String name, String domainName, boolean active,
                     LocalDateTime createdAt, LocalDateTime modifiedAt) {
        this.agencyId = agencyId;
        this.name = name;
        this.domainName = domainName;
        this.active = active;
        this.createdAt = createdAt;
        this.modifiedAt = modifiedAt;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(Long agencyId) {
        this.agencyId = agencyId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDomainName() {
        return domainName;
    }

    public void setDomainName(String domainName) {
        this.domainName = domainName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt;
    }

    public void setModifiedAt(LocalDateTime modifiedAt) {
        this.modifiedAt = modifiedAt;
    }
}
