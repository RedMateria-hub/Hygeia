package org.example.clients.entities;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.example.agencies.entities.Agency;
import org.example.contracts.entities.Contract;
import org.example.shifts.entities.Shift;
import org.example.users.entities.ClientUser;
import org.example.users.entities.Employee;
import jakarta.persistence.*;

@Entity
@Table(name = "clients")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "client_id")
    private Long clientId;

    @Column(name = "name", nullable = false)
    private String name;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Shift> shifts = new HashSet<>();

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ClientUser> clientUsers = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "client_employee",
            joinColumns = @JoinColumn(name = "client_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id", referencedColumnName = "user_id")
    )
    private Set<Employee> employees = new HashSet<>();

    @ManyToMany(mappedBy = "clients", fetch = FetchType.LAZY)
    private Set<Agency> agencies = new HashSet<>();

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Contract> contracts = new HashSet<>();

    @Column(name = "is_active")
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "modified_at")
    private LocalDateTime modifiedAt;

    protected Client() {
    }

    protected Client(String name) {
        this.name = name;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<Shift> getShifts() {
        return shifts;
    }

    public Set<Employee> getEmployees() {
        return employees;
    }

    public Set<ClientUser> getClientUsers() {
        return clientUsers;
    }

    public Set<Agency> getAgencies() {
        return agencies;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt;
    }

    public void addShift(Shift shift) {
        if (shift != null && shifts.add(shift)) {
            shift.setClient(this);
        }
    }

    public void removeShift(Shift shift) {
        if (shift != null && shifts.remove(shift)) {
            shift.setClient(null);
        }
    }

    public void addClientUser(ClientUser clientUser){
        if (clientUser != null && clientUsers.add(clientUser))
            clientUser.setClient(this);
    }

    public void removeClientUser(ClientUser clientUser){
        if (clientUsers.remove(clientUser))
            clientUser.setClient(null);
    }

    public void addEmployee(Employee employee) {
        if (employee != null && employees.add(employee)) {
            employee.addClient(this);
        }
    }

    public void removeEmployee(Employee employee) {
        if (employee != null && employees.remove(employee)) {
            employee.removeClient(this);
        }
    }

    public void addAgency(Agency agency) {
        if (agency != null && agencies.add(agency)) {
            agency.addClient(this);
        }
    }

    public void removeAgency(Agency agency) {
        if (agency != null && agencies.remove(agency)) {
            agency.removeClient(this);
        }
    }

    public Set<Contract> getContracts() {
        return contracts;
    }

    public void addContract(Contract contract) {
        if (contracts.add(contract))
            contract.setClient(this);
    }

    public void removeContract(Contract contract) {
        if (contracts.remove((contract)))
            contract.setClient(null);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        modifiedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        modifiedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Client)) return false;
        Client client = (Client) o;
        return clientId != null && clientId.equals(client.clientId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
