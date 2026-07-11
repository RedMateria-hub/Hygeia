package org.example.shifts.dtos;

import org.example.contracts.entities.Contract;
import org.example.shifts.enums.*;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ShiftDTO {
    private Long shiftId;
    private Long employeeId;
    private String employeeName;
    private Long clientId;
    private String clientName;
    private String address;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private ShiftStatus shiftStatus;
    private ShiftTime shiftTime;
    private BigDecimal pay;
    private String department;
    private Long contractId;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public ShiftDTO() {
    }

    public ShiftDTO(Long shiftId, Long employeeId, String employeeName, Long clientId, String clientName,
                    String address, LocalDate date, LocalTime startTime, LocalTime endTime, ShiftStatus shiftStatus,
                    ShiftTime shiftTime, BigDecimal pay, String department, Long contractId,
                    LocalDateTime createdAt, LocalDateTime modifiedAt) {
        this.shiftId = shiftId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.clientId = clientId;
        this.clientName = clientName;
        this.address = address;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.shiftStatus = shiftStatus;
        this.shiftTime = shiftTime;
        this.pay = pay;
        this.department = department;
        this.contractId = contractId;
        this.createdAt = createdAt;
        this.modifiedAt = modifiedAt;
    }

    public Long getShiftId() {
        return shiftId;
    }

    public void setShiftId(Long shiftId) {
        this.shiftId = shiftId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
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

    public ShiftStatus getShiftStatus() {
        return shiftStatus;
    }

    public void setShiftStatus(ShiftStatus shiftStatus) {
        this.shiftStatus = shiftStatus;
    }

    public ShiftTime getShiftTime() {
        return shiftTime;
    }

    public void setShiftTime(ShiftTime shiftTime) {
        this.shiftTime = shiftTime;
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
