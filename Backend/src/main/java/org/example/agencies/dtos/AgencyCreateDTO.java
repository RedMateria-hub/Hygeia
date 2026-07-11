package org.example.agencies.dtos;

import jakarta.validation.constraints.*;

public class AgencyCreateDTO {

    @NotBlank(message = "Name is required")
    @Size(max = 50, message = "Name must not exceed 50 characters")
    private String name;
    @NotBlank(message = "Domain name is required")
    @Size(max = 20, message = "Domain name must not exceed 20 characters")
    private String domainName;

    public AgencyCreateDTO() {
    }

    public AgencyCreateDTO(String name, String domainName) {
        this.name = name;
        this.domainName = domainName;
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
}