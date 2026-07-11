package org.example.users.repositories;

import org.example.users.entities.ClientUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientUserRepository extends JpaRepository<ClientUser, Long> {
    List<ClientUser> findByClientClientId(Long clientId);
}
