package org.example.shifts.dtos;

import org.example.contracts.entities.Contract;
import org.example.shifts.enums.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class OrientationDTO extends ShiftDTO {
    private String trainer;
    private BigDecimal fee;

    public OrientationDTO() {
    }

    public OrientationDTO(Long shiftId, Long employeeId, String employeeName, Long clientId, String clientName,
                          String address, LocalDate date, LocalTime startTime, LocalTime endTime,
                          ShiftStatus shiftStatus, ShiftTime shiftTime, BigDecimal pay, String department,
                          Long contractId, LocalDateTime createdAt, LocalDateTime modifiedAt, String trainer,
                          BigDecimal fee) {
        super(shiftId, employeeId, employeeName, clientId, clientName, address, date, startTime, endTime,
                shiftStatus, shiftTime, pay, department, contractId, createdAt, modifiedAt);
        this.trainer = trainer;
        this.fee = fee;
    }

    public String getTrainer() {
        return trainer;
    }

    public void setTrainer(String trainer) {
        this.trainer = trainer;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
}
