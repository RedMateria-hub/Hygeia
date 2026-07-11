package org.example.clients.dtos;

import org.example.users.dtos.ClientUserDTO;

import java.time.LocalDateTime;

public class IndividualClientDTO extends ClientDTO {
    private String address;

    public IndividualClientDTO() {
    }

    public IndividualClientDTO(Long clientId, String name, boolean active, LocalDateTime createdAt,
                               LocalDateTime modifiedAt, String address) {
        super(clientId, name, active, createdAt, modifiedAt);
        this.address = address;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
