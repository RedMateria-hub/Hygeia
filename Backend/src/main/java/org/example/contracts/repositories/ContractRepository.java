package org.example.contracts.repositories;

import org.example.contracts.entities.Contract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Long> {
    List<Contract> findByAgency_AgencyId(Long agencyId);
    List<Contract> findByClient_ClientId(Long clientId);
    List<Contract> findByClient_ClientIdAndActiveTrue(Long clientId);
    List<Contract> findByEmployee_UserId(Long employeeId);
}


