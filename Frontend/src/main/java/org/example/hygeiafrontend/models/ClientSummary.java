package org.example.hygeiafrontend.models;

public class ClientSummary {

    private Long clientId;
    private String name;
    private boolean active;

    public Long getClientId() {
        return clientId;
    }

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return name + " (" + (active ? "Active" : "Inactive") + ")";
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}