package org.example.clients.services;

import org.example.agencies.entities.Agency;
import org.example.agencies.repositories.AgencyRepository;
import org.example.clients.dtos.IndividualClientCreateDTO;
import org.example.clients.dtos.IndividualClientDTO;
import org.example.clients.entities.Client;
import org.example.clients.entities.IndividualClient;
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
public class IndividualClientService {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final AgencyRepository agencyRepository;
    private final ShiftRepository shiftRepository;
    private final FileLogger fileLogger;
    private final CurrentUserService currentUserService;
    private final PermissionService permissionService;

    public IndividualClientService(ClientRepository clientRepository,
                                   EmployeeRepository employeeRepository,
                                   AgencyRepository agencyRepository,
                                   ShiftRepository shiftRepository,
                                   FileLogger fileLogger,
                                   CurrentUserService currentUserService,
                                   PermissionService permissionService) {
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.agencyRepository = agencyRepository;
        this.shiftRepository = shiftRepository;
        this.fileLogger = fileLogger;
        this.currentUserService = currentUserService;
        this.permissionService = permissionService;
    }

    public List<IndividualClientDTO> getAllIndividualClients() {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CLIENTS);
        return clientRepository.findAll()
                .stream()
                .filter(client -> client instanceof IndividualClient)
                .map(client -> (IndividualClient) client)
                .map(IndividualClientMapper::toDTO)
                .toList();
    }

    public IndividualClientDTO getIndividualClientById(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CLIENTS);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("IndividualClient not found with id: " + id));

        if (!(client instanceof IndividualClient individualClient)) {
            throw new InvalidResourceTypeException("Client with id " + id + " is not an IndividualClient");
        }

        return IndividualClientMapper.toDTO(individualClient);
    }

    @Transactional
    public IndividualClientDTO createIndividualClient(IndividualClientCreateDTO createDTO) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.ADD_CLIENTS);
        IndividualClient individualClient = IndividualClientMapper.toEntity(createDTO);
        IndividualClient savedClient = clientRepository.save(individualClient);
        return IndividualClientMapper.toDTO(savedClient);
    }

    @Transactional
    public IndividualClientDTO updateIndividualClient(Long id, IndividualClientCreateDTO updateDTO) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("IndividualClient not found with id: " + id));

        ensureCurrentUserCanAccessClient(client);

        if (!(client instanceof IndividualClient individualClient)) {
            throw new InvalidResourceTypeException("Client with id " + id + " is not an IndividualClient");
        }

        IndividualClientMapper.updateEntityFromDTO(updateDTO, individualClient);
        IndividualClient updatedClient = clientRepository.save(individualClient);

        return IndividualClientMapper.toDTO(updatedClient);
    }

    @Transactional
    public void deleteIndividualClient(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.REMOVE_CLIENTS);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("IndividualClient not found with id: " + id));

        ensureCurrentUserCanAccessClient(client);

        if (!(client instanceof IndividualClient)) {
            throw new InvalidResourceTypeException("Client with id " + id + " is not an IndividualClient");
        }

        clientRepository.delete(client);
    }

    public List<IndividualClientDTO> searchIndividualClientsByName(String name) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CLIENTS);
        List<IndividualClientDTO> clients = clientRepository.findByNameContainingIgnoreCase(name).stream()
                .filter(client -> client instanceof IndividualClient)
                .map(client -> IndividualClientMapper.toDTO((IndividualClient) client))
                .collect(Collectors.toList());

        if (clients.isEmpty()) {
            throw new ResourceNotFoundException("No IndividualClient found with name: " + name);
        }

        return clients;
    }

    @Transactional
    public IndividualClientDTO addEmployeeToIndividualClient(Long clientId, Long employeeId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        ensureCurrentUserCanAccessClient(client);

        if (!(client instanceof IndividualClient individualClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not an IndividualClient");
        }

        if (individualClient.getEmployees().contains(employee)) {
            throw new InvalidRequestException("Employee with id " + employeeId +
                    " is already assigned to this client.");
        }

        individualClient.addEmployee(employee);
        IndividualClient savedClient = clientRepository.save(individualClient);

        fileLogger.log("individual_client.log", "ADD_EMPLOYEE_TO_CLIENT",
                "Client ID=" + clientId + " Employee ID=" + employeeId);

        return IndividualClientMapper.toDTO(savedClient);
    }

    @Transactional
    public IndividualClientDTO removeEmployeeFromIndividualClient(Long clientId, Long employeeId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        ensureCurrentUserCanAccessClient(client);

        if (!(client instanceof IndividualClient individualClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not an IndividualClient");
        }

        if (!individualClient.getEmployees().contains(employee)) {
            throw new InvalidRequestException("Employee with id " + employeeId +
                    " is not assigned to this client.");
        }

        individualClient.removeEmployee(employee);
        IndividualClient savedClient = clientRepository.save(individualClient);

        fileLogger.log("individual_client.log", "REMOVE_EMPLOYEE_FROM_CLIENT",
                "Client ID=" + clientId + " Employee ID=" + employeeId);

        return IndividualClientMapper.toDTO(savedClient);
    }

    @Transactional
    public IndividualClientDTO addAgencyToIndividualClient(Long clientId, Long agencyId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        ensureCurrentUserCanAccessClient(client);

        if (!(client instanceof IndividualClient individualClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not an IndividualClient");
        }

        if (individualClient.getAgencies().contains(agency)) {
            throw new InvalidRequestException("Agency with id " + agencyId +
                    " is already assigned to this client.");
        }

        individualClient.addAgency(agency);
        IndividualClient savedClient = clientRepository.save(individualClient);

        fileLogger.log("individual_client.log", "ADD_AGENCY_TO_CLIENT",
                "Client ID=" + clientId + " Agency ID=" + agencyId);

        return IndividualClientMapper.toDTO(savedClient);
    }

    @Transactional
    public IndividualClientDTO removeAgencyFromIndividualClient(Long clientId, Long agencyId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        ensureCurrentUserCanAccessClient(client);

        if (!(client instanceof IndividualClient individualClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not an IndividualClient");
        }

        if (!individualClient.getAgencies().contains(agency)) {
            throw new InvalidRequestException("Agency with id " + agencyId +
                    " is not assigned to this client.");
        }

        individualClient.removeAgency(agency);
        IndividualClient savedClient = clientRepository.save(individualClient);

        fileLogger.log("individual_client.log", "REMOVE_AGENCY_FROM_CLIENT",
                "Client ID=" + clientId + " Agency ID=" + agencyId);

        return IndividualClientMapper.toDTO(savedClient);
    }

    @Transactional
    public IndividualClientDTO addShiftToIndividualClient(Long clientId, Long shiftId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + shiftId));

        ensureCurrentUserCanAccessClient(client);

        if (!(client instanceof IndividualClient individualClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not an IndividualClient");
        }

        if (shift.getClient() != null) {
            if (shift.getClient().getClientId().equals(clientId)) {
                throw new InvalidRequestException("Client already has this shift.");
            }

            throw new InvalidRequestException("Shift already has another client.");
        }

        individualClient.addShift(shift);
        IndividualClient savedClient = clientRepository.save(individualClient);

        fileLogger.log("individual_client.log", "ADD_SHIFT_TO_CLIENT",
                "Client ID=" + clientId + " Shift ID=" + shiftId);

        return IndividualClientMapper.toDTO(savedClient);
    }

    @Transactional
    public IndividualClientDTO removeShiftFromIndividualClient(Long clientId, Long shiftId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_CLIENTS);
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + shiftId));

        ensureCurrentUserCanAccessClient(client);

        if (!(client instanceof IndividualClient individualClient)) {
            throw new InvalidRequestException("Client with id " + clientId + " is not an IndividualClient");
        }

        if (shift.getClient() == null || !shift.getClient().getClientId().equals(clientId)) {
            throw new InvalidRequestException("Client doesn't have this shift.");
        }

        individualClient.removeShift(shift);
        IndividualClient savedClient = clientRepository.save(individualClient);

        fileLogger.log("individual_client.log", "REMOVE_SHIFT_FROM_CLIENT",
                "Client ID=" + clientId + " Shift ID=" + shiftId);

        return IndividualClientMapper.toDTO(savedClient);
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
