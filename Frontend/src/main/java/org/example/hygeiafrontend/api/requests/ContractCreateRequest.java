package org.example.hygeiafrontend.api.requests;

import java.math.BigDecimal;

public class ContractCreateRequest {

    private final Long agencyId;
    private final Long clientId;
    private final Long employeeId;
    private final BigDecimal agencyPercentage;
    private final String startDate;
    private final String endDate;

    public ContractCreateRequest(Long agencyId,
                                 Long clientId,
                                 Long employeeId,
                                 BigDecimal agencyPercentage,
                                 String startDate,
                                 String endDate) {
        this.agencyId = agencyId;
        this.clientId = clientId;
        this.employeeId = employeeId;
        this.agencyPercentage = agencyPercentage;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public Long getClientId() {
        return clientId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public BigDecimal getAgencyPercentage() {
        return agencyPercentage;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }
}
