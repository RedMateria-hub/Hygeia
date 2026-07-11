package org.example.users.repositories;

import org.example.users.entities.AgencyAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgencyAdminRepository extends JpaRepository<AgencyAdmin, Long> {
}
