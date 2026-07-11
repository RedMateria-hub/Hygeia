package org.example.hygeiafrontend.models;

public class ContractSummary {

    private Long contractId;
    private Long agencyId;
    private String agencyName;
    private Long clientId;
    private String clientName;
    private Long employeeId;
    private String employeeName;
    private String agencyPercentage;
    private String startDate;
    private String endDate;
    private boolean active;
    private String createdAt;

    public Long getContractId() {
        return contractId;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public String getAgencyName() {
        return agencyName;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getAgencyPercentage() {
        return agencyPercentage;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public boolean isActive() {
        return active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getDisplayName() {
        String safeClient = clientName == null ? "Unknown client" : clientName;
        String safeEmployee = employeeName == null ? "Unknown employee" : employeeName;
        String safeStart = startDate == null ? "No start date" : startDate;
        String safeEnd = endDate == null ? "Open ended" : endDate;
        String percentage = agencyPercentage == null ? "0" : agencyPercentage;
        String status = active ? "Active" : "Inactive";

        return "#" + contractId
                + " | " + safeClient
                + " ↔ " + safeEmployee
                + " | " + percentage + "%"
                + " | " + safeStart + " - " + safeEnd
                + " | " + status;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
