package org.example.clients.dtos;

import jakarta.validation.constraints.*;

import java.util.HashSet;
import java.util.Set;

public class CompanyClientCreateDTO extends  ClientCreateDTO {
    @NotEmpty(message = "At least one address is required")
    private Set<@NotBlank(message = "Address cannot be blank") String> addresses = new HashSet<>();

    public CompanyClientCreateDTO() {
    }

    public CompanyClientCreateDTO(String name, Set<String> addresses) {
        super(name);
        this.addresses = addresses != null ? new HashSet<>(addresses) : new HashSet<>();
    }

    public Set<String> getAddresses() {
        return addresses;
    }

    public void setAddresses(Set<String> addresses) {
        this.addresses = addresses != null ? new HashSet<>(addresses) : new HashSet<>();
    }
}
