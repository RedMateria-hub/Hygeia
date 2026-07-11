package org.example.agencies.services;

import jakarta.transaction.Transactional;
import org.example.agencies.dtos.AgencyCreateDTO;
import org.example.agencies.dtos.AgencyDTO;
import org.example.agencies.entities.Agency;
import org.example.agencies.mappers.AgencyMapper;
import org.example.agencies.repositories.AgencyRepository;
import org.example.clients.dtos.ClientDTO;
import org.example.clients.entities.Client;
import org.example.clients.entities.CompanyClient;
import org.example.clients.entities.IndividualClient;
import org.example.clients.mappers.CompanyClientMapper;
import org.example.clients.mappers.IndividualClientMapper;
import org.example.clients.repositories.ClientRepository;
import org.example.common.FileLogger;
import org.example.exceptions.*;
import org.example.users.dtos.EmployeeDTO;
import org.example.roles.entities.Role;
import org.example.roles.enums.Permission;
import org.example.roles.repositories.RoleRepository;
import org.example.roles.services.PermissionService;
import org.example.users.entities.AgencyAdmin;
import org.example.users.entities.Employee;
import org.example.users.mappers.EmployeeMapper;
import org.example.users.repositories.AgencyAdminRepository;
import org.example.users.repositories.EmployeeRepository;
import org.example.users.services.CurrentUserService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AgencyService {

    private final AgencyRepository agencyRepository;
    private final AgencyAdminRepository agencyAdminRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final FileLogger fileLogger;
    private final CurrentUserService currentUserService;
    private final RoleRepository roleRepository;
    private final PermissionService permissionService;

    public AgencyService(AgencyRepository agencyRepository,
                         AgencyAdminRepository agencyAdminRepository,
                         EmployeeRepository employeeRepository,
                         ClientRepository clientRepository,
                         FileLogger fileLogger,
                         CurrentUserService currentUserService,
                         RoleRepository roleRepository,
                         PermissionService permissionService) {
        this.agencyRepository = agencyRepository;
        this.agencyAdminRepository = agencyAdminRepository;
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.fileLogger = fileLogger;
        this.currentUserService = currentUserService;
        this.roleRepository = roleRepository;
        this.permissionService = permissionService;
    }

    @Transactional
    public AgencyDTO createAgency(AgencyCreateDTO dto) {
        if (agencyRepository.existsByDomainName(dto.getDomainName())) {
            throw new DuplicateResourceException("An agency with this domain name already exists.");
        }

        Agency agency = AgencyMapper.toEntity(dto);
        Agency savedAgency = agencyRepository.save(agency);
        createSuperAdminRole(savedAgency);

        fileLogger.log("agency.log", "CREATE", "Agency ID=" + savedAgency.getAgencyId());

        return AgencyMapper.toDTO(savedAgency);
    }

    public AgencyDTO getAgencyById(Long agencyId) {
        permissionService.require(Permission.VIEW_AGENCY);
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        fileLogger.log("agency.log", "GET", "Agency ID=" + agencyId);

        return AgencyMapper.toDTO(agency);
    }

    public List<AgencyDTO> getAllAgencies() {
        permissionService.require(Permission.VIEW_AGENCY);
        Long currentAgencyId = currentUserService.getCurrentAgencyId();

        return agencyRepository.findById(currentAgencyId)
                .stream()
                .map(AgencyMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AgencyDTO updateAgency(Long agencyId, AgencyCreateDTO dto) {
        permissionService.require(Permission.UPDATE_AGENCY);
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        if (!agency.getDomainName().equals(dto.getDomainName())
                && agencyRepository.existsByDomainName(dto.getDomainName())) {
            throw new DuplicateResourceException("An agency with this domain name already exists.");
        }

        AgencyMapper.updateEntityFromDTO(dto, agency);
        Agency updatedAgency = agencyRepository.save(agency);

        fileLogger.log("agency.log", "UPDATE", "Agency ID=" + updatedAgency.getAgencyId());

        return AgencyMapper.toDTO(updatedAgency);
    }

    @Transactional
    public void deleteAgency(Long agencyId) {
        permissionService.require(Permission.UPDATE_AGENCY);
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        fileLogger.log("agency.log", "DELETE", "Agency ID=" + agency.getAgencyId());

        agencyRepository.delete(agency);
    }

    public List<AgencyDTO> searchAgenciesByName(String name) {
        permissionService.require(Permission.VIEW_AGENCY);
        List<Agency> agencies = agencyRepository.findByNameContainingIgnoreCase(name);

        if (agencies.isEmpty()) {
            throw new ResourceNotFoundException("No agencies found with name: " + name);
        }

        return agencies.stream()
                .map(AgencyMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AgencyDTO addAgentToAgency(Long agencyId, Long agentId) {
        permissionService.require(Permission.MANAGE_ADMINS);
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        AgencyAdmin agencyAdmin = agencyAdminRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency Admin not found with id: " + agentId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        if (agency.getAdmins().contains(agencyAdmin)) {
            throw new DuplicateResourceException("Agent already exists in this agency");
        }

        agency.addAdmin(agencyAdmin);
        Agency savedAgency = agencyRepository.save(agency);
        createSuperAdminRole(savedAgency);

        fileLogger.log("agency.log", "ADD_AGENT_TO_AGENCY",
                "Agency ID=" + agency.getAgencyId() + " Agent ID=" + agentId);

        return AgencyMapper.toDTO(savedAgency);
    }

    @Transactional
    public AgencyDTO removeAgentFromAgency(Long agencyId, Long agentId) {
        permissionService.require(Permission.MANAGE_ADMINS);
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        AgencyAdmin agencyAdmin = agencyAdminRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency Admin not found with id: " + agentId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        if (!agency.getAdmins().contains(agencyAdmin)) {
            throw new DuplicateResourceException("Agent does not exist in this agency.");
        }

        agency.removeAdmin(agencyAdmin);
        Agency savedAgency = agencyRepository.save(agency);
        createSuperAdminRole(savedAgency);

        fileLogger.log("agency.log", "REMOVE_AGENT_FROM_AGENCY",
                "Agency ID=" + agency.getAgencyId() + " Agent ID=" + agentId);

        return AgencyMapper.toDTO(savedAgency);
    }

    @Transactional
    public AgencyDTO addEmployeeToAgency(Long agencyId, Long employeeId){
        permissionService.require(Permission.ADD_EMPLOYEES);
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        if (agency.getEmployees().contains(employee)) {
            throw new InvalidRequestException("Employee with id " + employeeId + " is already assigned to agency.");
        }

        agency.addEmployee(employee);
        Agency savedAgency = agencyRepository.save(agency);
        createSuperAdminRole(savedAgency);

        fileLogger.log("agency.log", "ADD_EMPLOYEE_TO_AGENCY",
                "Agency ID=" + agency.getAgencyId() + " Employee ID=" + employeeId);

        return AgencyMapper.toDTO(savedAgency);
    }

    @Transactional
    public AgencyDTO removeEmployeeFromAgency(Long agencyId, Long employeeId){
        permissionService.require(Permission.REMOVE_EMPLOYEES);
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        if (!agency.getEmployees().contains(employee)) {
            throw new InvalidRequestException("Employee with id " + employeeId + " is not assigned to agency.");
        }

        agency.removeEmployee(employee);
        Agency savedAgency = agencyRepository.save(agency);
        createSuperAdminRole(savedAgency);

        fileLogger.log("agency.log", "REMOVE_EMPLOYEE_FROM_AGENCY",
                "Agency ID=" + agency.getAgencyId() + " Employee ID=" + employeeId);

        return AgencyMapper.toDTO(savedAgency);
    }

    @Transactional
    public AgencyDTO addClientToAgency(Long agencyId, Long clientId) {
        permissionService.require(Permission.ADD_CLIENTS);
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        if (agency.getClients().contains(client))
            throw new InvalidRequestException("Client with id " + clientId + " is already assigned to agency.");

        agency.addClient(client);
        Agency savedAgency = agencyRepository.save(agency);
        createSuperAdminRole(savedAgency);

        fileLogger.log("agency.log", "ADD_CLIENT_TO_AGENCY",
                "Agency ID=" + agency.getAgencyId() + " Client ID=" + clientId);

        return AgencyMapper.toDTO(savedAgency);
    }

    @Transactional
    public AgencyDTO removeClientFromAgency(Long agencyId, Long clientId) {
        permissionService.require(Permission.REMOVE_CLIENTS);
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        if (!agency.getClients().contains(client)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not assigned to agency.");
        }

        agency.removeClient(client);
        Agency savedAgency = agencyRepository.save(agency);
        createSuperAdminRole(savedAgency);

        fileLogger.log("agency.log", "REMOVE_CLIENT_FROM_AGENCY",
                "Agency ID=" + agency.getAgencyId() + " Client ID=" + clientId);

        return AgencyMapper.toDTO(savedAgency);
    }

    public List<EmployeeDTO> getEmployeesByAgencyId(Long agencyId) {
        permissionService.requireAny(
                Permission.VIEW_EMPLOYEES,
                Permission.ADD_EMPLOYEES,
                Permission.UPDATE_EMPLOYEES,
                Permission.REMOVE_EMPLOYEES,
                Permission.VIEW_SHIFTS,
                Permission.CREATE_SHIFTS,
                Permission.UPDATE_SHIFTS,
                Permission.DELETE_SHIFTS,
                Permission.UPDATE_AGENCY,
                Permission.SEND_MESSAGES
        );
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        return agency.getEmployees()
                .stream()
                .map(EmployeeMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<ClientDTO> getClientsByAgencyId(Long agencyId) {
        permissionService.requireAny(
                Permission.VIEW_CLIENTS,
                Permission.ADD_CLIENTS,
                Permission.UPDATE_CLIENTS,
                Permission.REMOVE_CLIENTS,
                Permission.VIEW_SHIFTS,
                Permission.CREATE_SHIFTS,
                Permission.UPDATE_SHIFTS,
                Permission.DELETE_SHIFTS,
                Permission.UPDATE_AGENCY,
                Permission.SEND_MESSAGES
        );
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        ensureCurrentAdminBelongsToAgency(agencyId);

        return agency.getClients()
                .stream()
                .map(client -> {
                    if (client instanceof CompanyClient companyClient) {
                        return CompanyClientMapper.toDTO(companyClient);
                    }

                    if (client instanceof IndividualClient individualClient) {
                        return IndividualClientMapper.toDTO(individualClient);
                    }

                    throw new InvalidResourceTypeException("Unknown client type.");
                })
                .collect(Collectors.toList());
    }

    public List<EmployeeDTO> searchEmployees(String query) {
        permissionService.requireAny(Permission.VIEW_EMPLOYEES, Permission.ADD_EMPLOYEES);
        return employeeRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        query,
                        query,
                        query
                )
                .stream()
                .map(EmployeeMapper::toDTO)
                .toList();
    }

    public List<ClientDTO> searchClients(String query) {
        permissionService.requireAny(Permission.VIEW_CLIENTS, Permission.ADD_CLIENTS);
        return clientRepository
                .findByNameContainingIgnoreCase(query)
                .stream()
                .map(this::mapClientToDTO)
                .toList();
    }


    private void createSuperAdminRole(Agency agency) {
        if (agency.getAgencyId() != null
                && roleRepository.existsByAgency_AgencyIdAndNameIgnoreCase(agency.getAgencyId(), "Super Admin")) {
            return;
        }

        Role superAdminRole = new Role("Super Admin", agency, true);
        superAdminRole.setPermissions(new HashSet<>(Arrays.asList(Permission.values())));
        roleRepository.save(superAdminRole);
    }

    private ClientDTO mapClientToDTO(Client client) {
        if (client instanceof CompanyClient companyClient) {
            return CompanyClientMapper.toDTO(companyClient);
        }

        if (client instanceof IndividualClient individualClient) {
            return IndividualClientMapper.toDTO(individualClient);
        }

        throw new InvalidResourceTypeException("Unknown client type.");
    }

    private void ensureCurrentAdminBelongsToAgency(Long agencyId) {
        Long currentAdminAgencyId = currentUserService.getCurrentAgencyId();

        if (!currentAdminAgencyId.equals(agencyId)) {
            throw new InvalidRequestException("You can only manage your own agency.");
        }
    }
}
