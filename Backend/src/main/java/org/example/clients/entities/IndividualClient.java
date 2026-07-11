package org.example.clients.entities;

import org.example.users.entities.ClientUser;
import jakarta.persistence.*;

@Entity
@Table(name = "individual_clients")
@PrimaryKeyJoinColumn(name = "client_id")
public class IndividualClient extends Client {
    @Column(name = "address", nullable = false)
    private String address;

    public IndividualClient(String name, String address) {
        super(name);
        this.address = address;
    }

    public IndividualClient() {

    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
