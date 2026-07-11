package org.example.clients.entities;

import org.example.agencies.entities.Agency;
import org.example.shifts.entities.Shift;
import org.example.users.entities.ClientUser;
import org.example.users.entities.Employee;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "company_clients")
@PrimaryKeyJoinColumn(name = "client_id")
public class CompanyClient extends Client {
    @ElementCollection
    @CollectionTable(name = "company_client_addresses",
                     joinColumns = @JoinColumn(name = "client_id"))
    @Column(name = "address")
    private Set<String> addresses = new HashSet<>();

    public CompanyClient() {
    }

    public CompanyClient(String name, Set<String> addresses) {
        super(name);
        this.addresses = addresses != null ? new HashSet<>(addresses) : new HashSet<>();
    }

    public Set<String> getAddresses() {
        return addresses;
    }

    public void addAddress(String address) {
        if (address != null && !address.isBlank())
            addresses.add(address);
    }

    public void removeAddress(String address) {
        if (address != null)
            addresses.remove(address);
    }
}
