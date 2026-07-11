package org.example.shifts.dtos;

import jakarta.validation.constraints.*;
import org.example.shifts.enums.*;
import org.example.users.dtos.ClientUserCreateDTO;
import org.example.users.dtos.EmployeeCreateDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class ShiftCreateDTO {
    //@NotNull(message = "Employee ID is required")
    //@Positive(message = "Employee ID must be positive")
    private Long employeeId;

    @NotNull(message = "Client ID is required")
    @Positive(message = "Client ID must be positive")
    private Long clientId;

    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @NotNull(message = "Pay is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Pay must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Pay must have up to 10 integer digits and 2 decimal places")
    private BigDecimal pay;

    @NotBlank(message = "Department is required")
    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    //@NotNull(message = "Contract ID is required")
    //@Positive(message = "Contract ID must be positive")
    private Long contractId;


    public ShiftCreateDTO() {
    }

    public ShiftCreateDTO(Long employeeId, Long clientId, String address,
                          LocalDate date, LocalTime startTime, LocalTime endTime,
                          BigDecimal pay, String department, Long contractId) {
        this.employeeId = employeeId;
        this.clientId = clientId;
        this.address = address;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.pay = pay;
        this.department = department;
        this.contractId = contractId;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getPay() {
        return pay;
    }

    public void setPay(BigDecimal pay) {
        this.pay = pay;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }
}
