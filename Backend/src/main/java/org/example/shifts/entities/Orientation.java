package org.example.shifts.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import org.example.clients.entities.Client;
import org.example.contracts.entities.Contract;
import org.example.users.entities.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "orientations")
@PrimaryKeyJoinColumn(name = "shift_id")
public class Orientation extends Shift {
    @Column(name="trainer", nullable = false)
    private String trainer;

    @Column(name="fee")
    private BigDecimal fee;

    public Orientation() {
    }

    public Orientation(Employee employee, Client client, String address, LocalDate date, LocalTime startTime,
                       LocalTime endTime, BigDecimal pay, String department, Contract contract,
                       String trainer, BigDecimal fee) {
        super(employee, client, address, date, startTime, endTime, pay, department, contract);
        this.trainer = trainer;
        this.fee = fee;
    }

    public String getTrainer() {
        return trainer;
    }

    public void setTrainer(String orientator) {
        this.trainer = orientator;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
}
