package org.example.shifts.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class OrientationCreateDTO extends ShiftCreateDTO {
    @NotBlank(message = "Trainer's name is required")
    private String trainer;

    @NotNull(message = "Fee is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Fee must be greater or equal to 0")
    @Digits(integer = 10, fraction = 2, message = "Fee must have up to 10 integer digits and 2 decimal places")
    private BigDecimal fee;

    public OrientationCreateDTO() {
    }

    public OrientationCreateDTO(Long employeeId, Long clientId, String address, LocalDate date, LocalTime startTime,
                                LocalTime endTime, BigDecimal pay, String department, Long contractId,
                                String trainer, BigDecimal fee) {
        super(employeeId, clientId, address, date, startTime, endTime, pay, department, contractId);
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
