package org.example.roles.repositories;

import org.example.roles.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    List<Role> findByAgency_AgencyId(Long agencyId);

    boolean existsByAgency_AgencyIdAndNameIgnoreCase(Long agencyId, String name);
}
