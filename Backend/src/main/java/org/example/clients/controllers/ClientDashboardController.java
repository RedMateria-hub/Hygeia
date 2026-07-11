package org.example.clients.controllers;

import org.example.agencies.dtos.AgencyDTO;
import org.example.agencies.mappers.AgencyMapper;
import org.example.clients.entities.Client;
import org.example.clients.repositories.ClientRepository;
import org.example.contracts.dtos.ContractDTO;
import org.example.contracts.mappers.ContractMapper;
import org.example.contracts.repositories.ContractRepository;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.shifts.dtos.ShiftDTO;
import org.example.shifts.mappers.ShiftMapper;
import org.example.users.dtos.AgencyAdminDTO;
import org.example.users.dtos.ClientUserDTO;
import org.example.users.dtos.EmployeeDTO;
import org.example.users.mappers.AgencyAdminMapper;
import org.example.users.mappers.ClientUserMapper;
import org.example.users.mappers.EmployeeMapper;
import org.example.users.services.CurrentUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientDashboardController {

    private final ClientRepository clientRepository;
    private final ContractRepository contractRepository;
    private final CurrentUserService currentUserService;

    public ClientDashboardController(ClientRepository clientRepository,
                                     ContractRepository contractRepository,
                                     CurrentUserService currentUserService) {
        this.clientRepository = clientRepository;
        this.contractRepository = contractRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/{clientId}/employees")
    public ResponseEntity<List<EmployeeDTO>> getClientEmployees(@PathVariable Long clientId) {
        Client client = findAllowedClient(clientId);

        List<EmployeeDTO> employees = client.getEmployees()
                .stream()
                .map(EmployeeMapper::toDTO)
                .toList();

        return ResponseEntity.ok(employees);
    }

    @GetMapping("/{clientId}/agencies")
    public ResponseEntity<List<AgencyDTO>> getClientAgencies(@PathVariable Long clientId) {
        Client client = findAllowedClient(clientId);

        List<AgencyDTO> agencies = client.getAgencies()
                .stream()
                .filter(agency -> !currentUserService.isAgencyAdmin() ||
                        agency.getAgencyId().equals(currentUserService.getCurrentAgencyId()))
                .map(AgencyMapper::toDTO)
                .toList();

        return ResponseEntity.ok(agencies);
    }

    @GetMapping("/{clientId}/users")
    public ResponseEntity<List<ClientUserDTO>> getClientUsers(@PathVariable Long clientId) {
        Client client = findAllowedClient(clientId);

        List<ClientUserDTO> users = client.getClientUsers()
                .stream()
                .map(ClientUserMapper::toDTO)
                .toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/{clientId}/agency-admins")
    public ResponseEntity<List<AgencyAdminDTO>> getAgencyAdminsForClient(@PathVariable Long clientId) {
        Client client = findAllowedClient(clientId);

        List<AgencyAdminDTO> admins = client.getAgencies()
                .stream()
                .filter(agency -> !currentUserService.isAgencyAdmin() ||
                        agency.getAgencyId().equals(currentUserService.getCurrentAgencyId()))
                .flatMap(agency -> agency.getAdmins().stream())
                .map(AgencyAdminMapper::toDTO)
                .toList();

        return ResponseEntity.ok(admins);
    }


    @GetMapping("/{clientId}/contracts")
    public ResponseEntity<List<ContractDTO>> getClientContracts(@PathVariable Long clientId) {
        Client client = findAllowedClient(clientId);

        List<ContractDTO> contracts = contractRepository.findByClient_ClientIdAndActiveTrue(client.getClientId())
                .stream()
                .filter(contract -> !currentUserService.isAgencyAdmin() ||
                        contract.getAgency() != null &&
                                contract.getAgency().getAgencyId().equals(currentUserService.getCurrentAgencyId()))
                .map(ContractMapper::toDTO)
                .toList();

        return ResponseEntity.ok(contracts);
    }

    @GetMapping("/{clientId}/shifts")
    public ResponseEntity<List<ShiftDTO>> getClientShifts(@PathVariable Long clientId) {
        Client client = findAllowedClient(clientId);

        // Contract is no longer used for shift visibility.
        // If an agency admin can access the client, they can see that client's shifts,
        // including pending shifts created with contract = null.
        List<ShiftDTO> shifts = client.getShifts()
                .stream()
                .map(ShiftMapper::toDTO)
                .toList();

        return ResponseEntity.ok(shifts);
    }

    private Client findAllowedClient(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client not found with id: " + clientId
                ));

        if (currentUserService.isClientUser()) {
            Long currentClientId = currentUserService.getCurrentClientId();

            if (!client.getClientId().equals(currentClientId)) {
                throw new InvalidRequestException("You can only view your own client dashboard.");
            }

            return client;
        }

        if (currentUserService.isAgencyAdmin()) {
            Long currentAgencyId = currentUserService.getCurrentAgencyId();

            boolean belongsToAgency = client.getAgencies()
                    .stream()
                    .anyMatch(agency -> agency.getAgencyId().equals(currentAgencyId));

            if (!belongsToAgency) {
                throw new InvalidRequestException("You can only view clients from your own agency.");
            }

            return client;
        }

        throw new InvalidRequestException("You are not allowed to view this client dashboard.");
    }
}
