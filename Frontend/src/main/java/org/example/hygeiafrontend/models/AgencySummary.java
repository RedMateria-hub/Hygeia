package org.example.hygeiafrontend.models;

public class AgencySummary {

    private Long agencyId;
    private String name;
    private String domainName;
    private boolean active;

    public Long getAgencyId() {
        return agencyId;
    }

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return name + " - " + domainName;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
