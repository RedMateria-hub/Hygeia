package org.example.shifts.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class TransportCreateDTO extends ShiftCreateDTO {
    @NotBlank(message = "Start location is required")
    private String startLocation;

    @NotBlank(message = "End location is required")
    private String endLocation;

    @NotNull(message = "Distance is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Distance must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Fee must have up to 10 integer digits and 2 decimal places")
    private BigDecimal distance;

    @NotBlank(message = "Patient's name is required")
    private String patient;

    public TransportCreateDTO() {
    }

    public TransportCreateDTO(Long employeeId, Long clientId, String address, LocalDate date, LocalTime startTime,
                              LocalTime endTime, BigDecimal pay, String department, Long contractId,
                              String startLocation, String endLocation, BigDecimal distance, String patient) {
        super(employeeId, clientId, address, date, startTime, endTime, pay, department, contractId);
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
