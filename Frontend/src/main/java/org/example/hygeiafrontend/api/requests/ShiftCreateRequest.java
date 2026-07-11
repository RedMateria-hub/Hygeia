package org.example.hygeiafrontend.api.requests;

import java.time.LocalDate;
import java.time.LocalTime;

public class ShiftCreateRequest {

    private final Long clientId;
    private final String address;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final String pay;
    private final String department;

    public ShiftCreateRequest(
            Long clientId,
            String address,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String pay,
            String department
    ) {
        this.clientId = clientId;
        this.address = address;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.pay = pay;
        this.department = department;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getAddress() {
        return address;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getPay() {
        return pay;
    }

    public String getDepartment() {
        return department;
    }


}