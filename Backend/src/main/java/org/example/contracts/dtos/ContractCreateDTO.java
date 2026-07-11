package org.example.contracts.dtos;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ContractCreateDTO {
    @NotNull(message = "Agency ID is required")
    @Positive(message = "Agency ID must be positive")
    private Long agencyId;

    @NotNull(message = "Client ID is required")
    @Positive(message = "Client ID must be positive")
    private Long clientId;

    @NotNull(message = "Employee ID is required")
    @Positive(message = "Employee ID must be positive")
    private Long employeeId;

    @NotNull(message = "Agency percentage is required")
    @DecimalMax(value = "100.0", message = "Percentage cannot exceed 100")
    private BigDecimal agencyPercentage;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    private LocalDate endDate;

    public ContractCreateDTO() {
    }

    public ContractCreateDTO(Long agencyId, Long clientId, Long employeeId, BigDecimal agencyPercentage,
                             LocalDate startDate, LocalDate endDate) {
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

    public void setAgencyId(Long agencyId) {
        this.agencyId = agencyId;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public BigDecimal getAgencyPercentage() {
        return agencyPercentage;
    }

    public void setAgencyPercentage(BigDecimal agencyPercentage) {
        this.agencyPercentage = agencyPercentage;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
