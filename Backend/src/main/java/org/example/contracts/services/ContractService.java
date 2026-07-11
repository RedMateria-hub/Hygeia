package org.example.contracts.services;

import org.example.agencies.entities.Agency;
import org.example.agencies.repositories.AgencyRepository;
import org.example.clients.entities.Client;
import org.example.clients.repositories.ClientRepository;
import org.example.contracts.dtos.ContractCreateDTO;
import org.example.contracts.dtos.ContractDTO;
import org.example.contracts.entities.Contract;
import org.example.contracts.mappers.ContractMapper;
import org.example.contracts.repositories.ContractRepository;
import org.example.exceptions.InvalidRequestException;
import org.example.roles.enums.Permission;
import org.example.roles.services.PermissionService;
import org.example.exceptions.ResourceNotFoundException;
import org.example.users.entities.Employee;
import org.example.users.repositories.EmployeeRepository;
import org.example.users.services.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ContractService {

    private final ContractRepository contractRepository;
    private final AgencyRepository agencyRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserService currentUserService;
    private final PermissionService permissionService;

    public ContractService(ContractRepository contractRepository,
                           AgencyRepository agencyRepository,
                           ClientRepository clientRepository,
                           EmployeeRepository employeeRepository,
                           CurrentUserService currentUserService,
                           PermissionService permissionService) {
        this.contractRepository = contractRepository;
        this.agencyRepository = agencyRepository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.currentUserService = currentUserService;
        this.permissionService = permissionService;
    }

    public List<ContractDTO> getAllContracts() {
        permissionService.require(Permission.VIEW_AGENCY);
        Long currentAgencyId = currentUserService.getCurrentAgencyId();

        return contractRepository.findByAgency_AgencyId(currentAgencyId)
                .stream()
                .map(ContractMapper::toDTO)
                .collect(Collectors.toList());
    }


    public List<ContractDTO> getContractsForCurrentEmployee() {
        Long currentEmployeeId = currentUserService.getCurrentEmployee().getUserId();

        return contractRepository.findByEmployee_UserId(currentEmployeeId)
                .stream()
                .map(ContractMapper::toDTO)
                .collect(Collectors.toList());
    }

    public ContractDTO getContractById(Long contractId) {
        permissionService.require(Permission.VIEW_AGENCY);
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found with id: " + contractId));

        ensureCurrentAdminBelongsToAgency(contract.getAgency().getAgencyId());

        return ContractMapper.toDTO(contract);
    }

    @Transactional
    public ContractDTO createContract(ContractCreateDTO dto) {
        permissionService.require(Permission.UPDATE_AGENCY);
        Agency agency = agencyRepository.findById(dto.getAgencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + dto.getAgencyId()));

        ensureCurrentAdminBelongsToAgency(dto.getAgencyId());

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));

        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + dto.getEmployeeId()));

        ensureEmployeeBelongsToAgency(agency, employee);
        ensureClientBelongsToAgency(agency, client);

        validateContractDates(dto.getStartDate(), dto.getEndDate());
        validateAgencyPercentage(dto.getAgencyPercentage());

        Contract contract = new Contract();
        contract.setAgency(agency);
        contract.setClient(client);
        contract.setEmployee(employee);
        contract.setActive(true);

        ContractMapper.mapCreateFields(dto, contract);

        Contract savedContract = contractRepository.save(contract);
        return ContractMapper.toDTO(savedContract);
    }

    @Transactional
    public ContractDTO updateContract(Long contractId, ContractCreateDTO dto) {
        permissionService.require(Permission.UPDATE_AGENCY);
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found with id: " + contractId));

        Agency agency = agencyRepository.findById(dto.getAgencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + dto.getAgencyId()));

        ensureCurrentAdminBelongsToAgency(contract.getAgency().getAgencyId());
        ensureCurrentAdminBelongsToAgency(dto.getAgencyId());

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));

        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + dto.getEmployeeId()));

        ensureEmployeeBelongsToAgency(agency, employee);
        ensureClientBelongsToAgency(agency, client);

        validateContractDates(dto.getStartDate(), dto.getEndDate());
        validateAgencyPercentage(dto.getAgencyPercentage());

        contract.setAgency(agency);
        contract.setClient(client);
        contract.setEmployee(employee);

        ContractMapper.mapCreateFields(dto, contract);

        Contract updatedContract = contractRepository.save(contract);
        return ContractMapper.toDTO(updatedContract);
    }

    @Transactional
    public ContractDTO setContractActiveStatus(Long contractId, boolean active) {
        permissionService.require(Permission.UPDATE_AGENCY);
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found with id: " + contractId));

        ensureCurrentAdminBelongsToAgency(contract.getAgency().getAgencyId());

        contract.setActive(active);

        Contract updatedContract = contractRepository.save(contract);
        return ContractMapper.toDTO(updatedContract);
    }

    @Transactional
    public void deleteContract(Long contractId) {
        permissionService.require(Permission.UPDATE_AGENCY);
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found with id: " + contractId));

        ensureCurrentAdminBelongsToAgency(contract.getAgency().getAgencyId());

        contractRepository.delete(contract);
    }


    private void ensureEmployeeBelongsToAgency(Agency agency, Employee employee) {
        boolean belongsToAgency = agency.getEmployees()
                .stream()
                .anyMatch(agencyEmployee -> agencyEmployee.getUserId().equals(employee.getUserId()));

        if (!belongsToAgency) {
            throw new InvalidRequestException("Employee does not belong to this agency");
        }
    }

    private void ensureClientBelongsToAgency(Agency agency, Client client) {
        boolean belongsToAgency = agency.getClients()
                .stream()
                .anyMatch(agencyClient -> agencyClient.getClientId().equals(client.getClientId()));

        if (!belongsToAgency) {
            throw new InvalidRequestException("Client does not belong to this agency");
        }
    }

    private void validateContractDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            throw new InvalidRequestException("Start date is required.");
        }

        if (endDate != null && endDate.isBefore(startDate)) {
            throw new InvalidRequestException("End date cannot be before start date.");
        }
    }

    private void validateAgencyPercentage(BigDecimal agencyPercentage) {
        if (agencyPercentage == null) {
            throw new InvalidRequestException("Agency percentage is required.");
        }

        if (agencyPercentage.compareTo(BigDecimal.ZERO) < 0 ||
                agencyPercentage.compareTo(new BigDecimal("100")) > 0) {
            throw new InvalidRequestException("Agency percentage must be between 0 and 100.");
        }
    }

    private void ensureCurrentAdminBelongsToAgency(Long agencyId) {
        Long currentAdminAgencyId = currentUserService.getCurrentAgencyId();

        if (!currentAdminAgencyId.equals(agencyId)) {
            throw new InvalidRequestException("You can only manage your own agency.");
        }
    }
}