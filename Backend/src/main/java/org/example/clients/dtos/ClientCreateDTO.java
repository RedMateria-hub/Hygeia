package org.example.clients.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public abstract class ClientCreateDTO {
    @NotBlank(message = "Name is required")
    @Size(max = 50, message = "Name must not exceed 50 characters")
    private String name;

    public ClientCreateDTO() {
    }

    public  ClientCreateDTO(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
