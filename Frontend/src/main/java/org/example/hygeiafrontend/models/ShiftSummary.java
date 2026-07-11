package org.example.hygeiafrontend.models;

public class ShiftSummary {

    private Long shiftId;
    private Long employeeId;
    private String employeeName;
    private Long clientId;
    private String clientName;
    private String address;
    private String date;
    private String startTime;
    private String endTime;
    private String shiftStatus;
    private String shiftTime;
    private String pay;
    private String department;
    private Long contractId;

    public Long getShiftId() {
        return shiftId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public String getAddress() {
        return address;
    }

    public String getDate() {
        return date;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getShiftStatus() {
        return shiftStatus;
    }

    public String getPay() {
        return pay;
    }

    public String getDepartment() {
        return department;
    }

    public Long getContractId() {
        return contractId;
    }

    public boolean isPending() {
        return "Pending".equalsIgnoreCase(shiftStatus);
    }

    public boolean hasNoEmployeeAssigned() {
        return employeeId == null;
    }

    public String getDisplayName() {
        String clientPart = clientName == null ? "No client" : clientName;
        String employeePart = employeeName == null ? "No employee assigned" : employeeName;
        String statusPart = shiftStatus == null ? "Unknown" : shiftStatus;
        String departmentPart = department == null ? "" : " | " + department;

        return date + " | " + startTime + " - " + endTime
                + " | " + clientPart
                + departmentPart
                + " | " + employeePart
                + " | " + statusPart;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}