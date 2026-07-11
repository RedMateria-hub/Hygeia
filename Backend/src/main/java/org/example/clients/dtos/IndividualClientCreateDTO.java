package org.example.clients.dtos;

import jakarta.validation.constraints.NotBlank;
import org.example.users.dtos.ClientUserCreateDTO;

public class IndividualClientCreateDTO extends ClientCreateDTO {
    @NotBlank(message = "Address cannot be blank")
    private String address;

    public IndividualClientCreateDTO(){

    }

    public IndividualClientCreateDTO(String name, String address) {
        super(name);
        this.address = address;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
