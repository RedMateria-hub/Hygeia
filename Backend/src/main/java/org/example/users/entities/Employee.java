package org.example.users.entities;

import org.example.agencies.entities.Agency;
import jakarta.persistence.*;
import org.example.clients.entities.Client;
import org.example.shifts.entities.Shift;
import org.example.users.enums.EmployeeStatus;
import org.example.users.enums.EmployeeType;
import org.example.users.enums.UserGender;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "employees")
@PrimaryKeyJoinColumn(name = "user_id")
public class Employee extends User {
    @ManyToMany(mappedBy = "employees", fetch = FetchType.LAZY)
    private Set<Agency> agencies = new HashSet<>();

    @ManyToMany(mappedBy = "employees", fetch = FetchType.LAZY)
    private Set<Client> clients = new HashSet<>();

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Shift> shifts = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name="employee_type", nullable = false)
    private EmployeeType employeeType;
    
    @Enumerated(EnumType.STRING)
    @Column(name="employee_status", nullable = false)
    private EmployeeStatus employeeStatus;

    public Employee() {
    }

    public Employee(String firstName, String lastName, String passwordHash, String email, String phoneNumber,
                    LocalDate birthDate, UserGender gender, String profilePictureUrl, String profilePictureFilename,
                    String profilePictureContentType, EmployeeType employeeType, EmployeeStatus employeeStatus) {
        super(firstName, lastName, passwordHash, email, phoneNumber, birthDate, gender, profilePictureUrl,
                profilePictureFilename, profilePictureContentType);
        this.employeeType = employeeType;
        this.employeeStatus = employeeStatus;
    }

    public EmployeeStatus getEmployeeStatus() {
        return employeeStatus;
    }

    public void setEmployeeStatus(EmployeeStatus employeeStatus) {
        this.employeeStatus = employeeStatus;
    }

    public EmployeeType getEmployeeType() {
        return employeeType;
    }

    public void setEmployeeType(EmployeeType employeeType) {
        this.employeeType = employeeType;
    }

    public Set<Shift> getShifts() {
        return shifts;
    }

    public void addShift(Shift shift) {
        if (shifts.add(shift)) {
            shift.setEmployee(this);
        }
    }

    public void removeShift(Shift shift) {
        if (shifts.remove(shift)) {
            shift.setEmployee(null);
        }
    }

    public Set<Agency> getAgencies() {
        return agencies;
    }

    public void addAgency(Agency agency) {
        if (agencies.add(agency)) {
            agency.getEmployees().add(this);
        }
    }

    public void removeAgency(Agency agency) {
        if (agencies.remove(agency)) {
            agency.getEmployees().remove(this);
        }
    }

    public Set<Client> getClients() {
        return clients;
    }

    public void addClient(Client client) {
        if (clients.add(client)) {
            client.getEmployees().add(this);
        }
    }

    public void removeClient(Client client) {
        if (clients.remove(client)) {
            client.getEmployees().remove(this);
        }
    }
}
