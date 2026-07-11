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
@Table(name = "transports")
@PrimaryKeyJoinColumn(name = "shift_id")
public class Transport extends Shift {
    @Column(name="start_location", nullable = false)
    private String startLocation;

    @Column(name="end_location", nullable = false)
    private String endLocation;

    @Column(name="distance")
    private BigDecimal distance;

    @Column(name="patient", nullable = false)
    private String patient;

    public Transport() {
    }

    public Transport(Employee employee, Client client, String address, LocalDate date,
                     LocalTime startTime, LocalTime endTime, BigDecimal pay, String department, Contract contract,
                     String startLocation, String endLocation, BigDecimal distance, String patient) {
        super(employee, client, address, date, startTime, endTime, pay, department, contract);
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
