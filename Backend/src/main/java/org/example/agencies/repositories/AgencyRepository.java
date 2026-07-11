package org.example.agencies.repositories;

import org.example.agencies.entities.Agency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AgencyRepository extends JpaRepository<Agency, Long> {
    Optional<Agency> findByDomainName(String domainName);
    boolean existsByDomainName(String domainName);
    List<Agency> findByNameContainingIgnoreCase(String name);
}