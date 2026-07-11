package org.example.agencies.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.example.contracts.entities.Contract;
import org.example.roles.entities.Role;
import org.example.users.entities.AgencyAdmin;
import org.example.users.entities.Employee;
import org.example.clients.entities.Client;

@Entity
@Table(name = "agencies")
public class Agency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "agency_id")
    private Long agencyId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "domain_name", nullable = false, unique = true)
    private String domainName;

    @OneToMany(mappedBy = "agency", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AgencyAdmin> admins = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "agency_employee",
            joinColumns = @JoinColumn(name = "agency_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id", referencedColumnName = "user_id")
    )
    private Set<Employee> employees = new HashSet<>();

    @OneToMany(mappedBy = "agency", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Role> roles = new HashSet<>();

    @OneToMany(mappedBy = "agency", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Contract> contracts = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "agency_client",
            joinColumns = @JoinColumn(name = "agency_id"),
            inverseJoinColumns = @JoinColumn(name = "client_id")
    )
    private Set<Client> clients = new HashSet<>();

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "modified_at")
    private LocalDateTime modifiedAt;

    public Agency() {
    }

    public Agency(String name, String domainName) {
        this.name = name;
        this.domainName = domainName;
    }

    public Long getAgencyId() {
        return agencyId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDomainName() {
        return domainName;
    }

    public void setDomainName(String domainName) {
        this.domainName = domainName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Set<AgencyAdmin> getAdmins() {
        return admins;
    }

    public Set<Employee> getEmployees() {
        return employees;
    }

    public Set<Client> getClients() {
        return clients;
    }

    public void addAdmin(AgencyAdmin admin) {
        if (admins.add(admin)) {
            admin.setAgency(this);
        }
    }

    public void removeAdmin(AgencyAdmin admin) {
        if (admins.remove(admin)) {
            admin.setAgency(null);
        }
    }

    public void addEmployee(Employee employee) {
        if (employees.add(employee)) {
            employee.getAgencies().add(this);
        }
    }

    public void removeEmployee(Employee employee) {
        if (employees.remove(employee)) {
            employee.getAgencies().remove(this);
        }
    }

    public void addClient(Client client) {
        if (clients.add(client)) {
            client.getAgencies().add(this);
        }
    }

    public void removeClient(Client client) {
        if (clients.remove(client)) {
            client.getAgencies().remove(this);
        }
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void addRole(Role role) {
        if (roles.add(role)) {
            role.setAgency(this);
        }
    }

    public void removeRole(Role role){
        if (roles.remove(role))
            role.setAgency(null);
    }

    public Set<Contract> getContracts() {
        return contracts;
    }

    public void addContract(Contract contract) {
        if (contracts.add(contract))
            contract.setAgency(this);
    }

    public void removeContract(Contract contract) {
        if (contracts.remove((contract)))
            contract.setAgency(null);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt;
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
        if (!(o instanceof Agency)) return false;
        Agency agency = (Agency) o;
        return agencyId != null && agencyId.equals(agency.agencyId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}