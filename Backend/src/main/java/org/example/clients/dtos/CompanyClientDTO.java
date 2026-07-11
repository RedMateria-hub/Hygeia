package org.example.clients.dtos;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class CompanyClientDTO extends ClientDTO {
    private Set<String> addresses = new HashSet<>();

    public CompanyClientDTO() {
    }

    public CompanyClientDTO(Long id, String name, boolean active, LocalDateTime createdAt, LocalDateTime modifiedAt,
                            Set<String> addresses) {
        super(id, name, active, createdAt, modifiedAt);
        this.addresses = addresses != null ? new HashSet<>(addresses) : new HashSet<>();

    }

    public Set<String> getAddresses() {
        return addresses;
    }

    public void setAddresses(Set<String> addresses) {
        this.addresses = addresses != null ? new HashSet<>(addresses) : new HashSet<>();
    }
}
