package org.example.clients.services;

import org.example.agencies.entities.Agency;
import org.example.agencies.repositories.AgencyRepository;
import org.example.clients.dtos.CompanyClientCreateDTO;
import org.example.clients.dtos.CompanyClientDTO;
import org.example.clients.dtos.IndividualClientDTO;
import org.example.clients.entities.Client;
import org.example.clients.entities.CompanyClient;
import org.example.clients.entities.IndividualClient;
import org.example.clients.mappers.CompanyClientMapper;
import org.example.clients.mappers.IndividualClientMapper;
import org.example.clients.repositories.ClientRepository;
import org.example.common.FileLogger;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.InvalidResourceTypeException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.shifts.entities.Shift;
import org.example.shifts.repositories.ShiftRepository;
import org.example.users.entities.Employee;
import org.example.users.repositories.EmployeeRepository;
import org.example.users.services.CurrentUserService;
import org.example.roles.enums.Permission;
import org.example.roles.services.PermissionService;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CompanyClientService {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final AgencyRepository agencyRepository;
    private final ShiftRepository shiftRepository;
    private final FileLogger fileLogger;
    private final CurrentUserService currentUserService;
    private final PermissionService permissionService;

    public CompanyClientService(ClientRepository clientRepository, EmployeeRepository employeeRepository,
                                AgencyRepository agencyRepository ,ShiftRepository shiftRepository,
                                FileLogger fileLogger, CurrentUserService currentUserService,
                                PermissionService permissionService) {
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.agencyRepository = agencyRepository;
        this.shiftRepository = shiftRepository;
        this.fileLogger = fileLogger;
        this.currentUserService = currentUserService;
        this.permissionService = permissionService;
    }

    @Transactional
    public CompanyClientDTO createCompanyClient(CompanyClientCreateDTO createDTO) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.ADD_CLIENTS);
        CompanyClient companyClient = CompanyClientMapper.toEntity(createDTO);
        CompanyClient savedClient = (CompanyClient) clientRepository.save(companyClient);

        fileLogger.log("company_client.log", "CREATE", "Client ID=" + savedClient.getClientId());

        return CompanyClientMapper.toDTO(savedClient);
    }

    public CompanyClientDTO getCompanyClientById(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CLIENTS);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        if (!(client instanceof CompanyClient companyClient)) {
            throw new RuntimeException("Client with id " + id + " is not a CompanyClient");
        }

        fileLogger.log("company_client.log", "GET", "Client ID=" + id);

        return CompanyClientMapper.toDTO(companyClient);
    }

    public List<CompanyClientDTO> getAllCompanyClients() {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CLIENTS);
        return clientRepository.findAll().stream()
                .filter(client -> client instanceof CompanyClient)
                .map(client -> CompanyClientMapper.toDTO((CompanyClient) client))
                .toList();
    }

    @Transactional
    public CompanyClientDTO updateCompanyClient(Long id, CompanyClientCreateDTO updateDTO) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        if (!(client instanceof CompanyClient companyClient)) {
            throw new RuntimeException("Client with id " + id + " is not a CompanyClient");
        }

        ensureCurrentUserCanAccessClient(client);

        CompanyClientMapper.updateEntityFromDTO(updateDTO, companyClient);
        CompanyClient updatedClient = (CompanyClient) clientRepository.save(companyClient);

        return CompanyClientMapper.toDTO(updatedClient);
    }

    @Transactional
    public void deleteCompanyClient(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.REMOVE_CLIENTS);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        if (!(client instanceof CompanyClient)) {
            throw new InvalidResourceTypeException("Client with id " + id + " is not a CompanyClient");
        }

        ensureCurrentUserCanAccessClient(client);

        clientRepository.delete(client);
    }

    public List<CompanyClientDTO> searchCompanyClientsByName(String name) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CLIENTS);
        List<CompanyClientDTO> clients = clientRepository.findByNameContainingIgnoreCase(name).stream()
                .filter(client -> client instanceof CompanyClient)
                .map(client -> CompanyClientMapper.toDTO((CompanyClient) client))
                .collect(Collectors.toList());

        if (clients.isEmpty()) {
            throw new ResourceNotFoundException("No CompanyClient found with name: " + name);
        }

        return clients;
    }

    @Transactional
    public CompanyClientDTO addEmployeeToCompanyClient(Long clientId, Long employeeId){
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        if (!(client instanceof CompanyClient companyClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not a CompanyClient");
        }

        ensureCurrentUserCanAccessClient(client);

        if (companyClient.getEmployees().contains(employee))
            throw new InvalidRequestException("Employee with id " + employeeId +
                    " is already assigned to this client.");

        companyClient.addEmployee(employee);
        CompanyClient savedClient = clientRepository.save(companyClient);

        fileLogger.log("company_client.log", "ADD_EMPLOYEE_TO_CLIENT",
                "Client ID=" + clientId + " Employee ID=" + employeeId);

        return CompanyClientMapper.toDTO(savedClient);
    }

    @Transactional
    public CompanyClientDTO removeEmployeeFromCompanyClient(Long clientId, Long employeeId){
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        if (!(client instanceof CompanyClient companyClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not a CompanyClient");
        }

        ensureCurrentUserCanAccessClient(client);

        if (!companyClient.getEmployees().contains(employee))
            throw new InvalidRequestException("Employee with id " + employeeId + " is not assigned to this client.");

        companyClient.removeEmployee(employee);
        CompanyClient savedClient = clientRepository.save(companyClient);

        fileLogger.log("company_client.log", "REMOVE_EMPLOYEE_FROM_CLIENT",
                "Client ID=" + clientId + " Employee ID=" + employeeId);

        return CompanyClientMapper.toDTO(savedClient);
    }

    @Transactional
    public CompanyClientDTO addAgencyToCompanyClient(Long clientId, Long agencyId){
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        if (!(client instanceof CompanyClient companyClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not a CompanyClient");
        }

        ensureCurrentUserCanAccessClient(client);

        if (companyClient.getAgencies().contains(agency)){
            throw new InvalidRequestException("Agency with id " + agencyId +
                    " is already assigned to this client.");
        }

        companyClient.addAgency(agency);
        CompanyClient savedClient = clientRepository.save(companyClient);

        fileLogger.log("company_client.log", "ADD_AGENCY_TO_CLIENT",
                "Client ID=" + clientId + " Agency ID=" + agencyId);

        return CompanyClientMapper.toDTO(savedClient);
    }

    @Transactional
    public CompanyClientDTO removeAgencyFromCompanyClient(Long clientId, Long agencyId){
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        if (!(client instanceof CompanyClient companyClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not a CompanyClient");
        }

        ensureCurrentUserCanAccessClient(client);

        if (!companyClient.getAgencies().contains(agency)){
            throw new InvalidRequestException("Agency with id " + agencyId +
                    " is not assigned to this client.");
        }

        companyClient.removeAgency(agency);
        CompanyClient savedClient = clientRepository.save(companyClient);

        fileLogger.log("company_client.log", "REMOVE_AGENCY_FROM_CLIENT",
                "Client ID=" + clientId + " Agency ID=" + agencyId);

        return CompanyClientMapper.toDTO(savedClient);
    }

    @Transactional
    public CompanyClientDTO addShiftToCompanyClient(Long clientId, Long shiftId){
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + shiftId));

        ensureCurrentUserCanAccessClient(client);

        if (!(client instanceof CompanyClient companyClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not a CompanyClient");
        }

        if (shift.getClient() != null) {
            if (shift.getClient().getClientId().equals(clientId)) {
                throw new InvalidRequestException("Client already has this shift.");
            }

            throw new InvalidRequestException("Shift already has another client.");
        }

        companyClient.addShift(shift);
        CompanyClient savedClient = clientRepository.save(companyClient);

        fileLogger.log("company_client.log", "ADD_SHIFT_TO_CLIENT",
                "Client ID=" + clientId + " Shift ID=" + shiftId);

        return CompanyClientMapper.toDTO(savedClient);
    }

    @Transactional
    public CompanyClientDTO removeShiftFromCompanyClient(Long clientId, Long shiftId){
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + shiftId));

        ensureCurrentUserCanAccessClient(client);

        if (!(client instanceof CompanyClient companyClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not a CompanyClient");
        }

        if (shift.getClient() == null || !shift.getClient().getClientId().equals(clientId)) {
            throw new InvalidRequestException("Client doesn't have this shift.");
        }

        companyClient.removeShift(shift);
        CompanyClient savedClient = clientRepository.save(companyClient);

        fileLogger.log("company_client.log", "REMOVE_SHIFT_FROM_CLIENT",
                "Client ID=" + clientId + " Shift ID=" + shiftId);

        return CompanyClientMapper.toDTO(savedClient);
    }

    private void ensureCurrentUserCanAccessClient(Client client) {
        if (currentUserService.isClientUser()) {
            Long currentClientId = currentUserService.getCurrentClientId();

            if (!client.getClientId().equals(currentClientId)) {
                throw new InvalidRequestException("You can only access your own client data.");
            }

            return;
        }

        if (currentUserService.isAgencyAdmin()) {
            Long agencyId = currentUserService.getCurrentAgencyId();

            boolean belongsToAgency = client.getAgencies()
                    .stream()
                    .anyMatch(agency -> agency.getAgencyId().equals(agencyId));

            if (!belongsToAgency) {
                throw new InvalidRequestException("You can only access clients from your own agency.");
            }

            return;
        }

        throw new InvalidRequestException("You are not allowed to access this client.");
    }
}