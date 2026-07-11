package org.example.shifts.dtos;

import org.example.contracts.entities.Contract;
import org.example.shifts.enums.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class TransportDTO extends ShiftDTO {
    private String startLocation;
    private String endLocation;
    private BigDecimal distance;
    private String patient;

    public TransportDTO() {
    }

    public TransportDTO(Long shiftId, Long employeeId, String employeeName, Long clientId, String clientName,
                        String address, LocalDate date, LocalTime startTime, LocalTime endTime,
                        ShiftStatus shiftStatus, ShiftTime shiftTime, BigDecimal pay, String department,
                        Long contractId, LocalDateTime createdAt, LocalDateTime modifiedAt, String startLocation,
                        String endLocation, BigDecimal distance, String patient) {
        super(shiftId, employeeId, employeeName, clientId, clientName, address, date, startTime, endTime,
                shiftStatus, shiftTime, pay, department, contractId, createdAt, modifiedAt);
        this.startLocation = startLocation;
        this.endLocation = endLocation;
        this.distance = distance;
        this.patient = patient;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public void setStartLocation(String startLocation) {
        this.startLocation = startLocation;
    }

    public String getEndLocation() {
        return endLocation;
    }

    public void setEndLocation(String endLocation) {
        this.endLocation = endLocation;
    }

    public BigDecimal getDistance() {
        return distance;
    }

    public void setDistance(BigDecimal distance) {
        this.distance = distance;
    }

    public String getPatient() {
        return patient;
    }

    public void setPatient(String patient) {
        this.patient = patient;
    }
}
