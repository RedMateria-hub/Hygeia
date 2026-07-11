package org.example.clients.dtos;

import java.time.LocalDateTime;
import java.util.List;

public abstract class ClientDTO {
    private Long clientId;
    private String name;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public ClientDTO() {
    }

    public ClientDTO(Long clientId, String name, boolean active,
                     LocalDateTime createdAt, LocalDateTime modifiedAt) {
        this.name = name;
        this.clientId = clientId;
        this.active = active;
        this.createdAt = createdAt;
        this.modifiedAt = modifiedAt;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
