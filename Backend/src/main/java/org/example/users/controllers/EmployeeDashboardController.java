package org.example.users.controllers;

import org.example.agencies.dtos.AgencyDTO;
import org.example.agencies.mappers.AgencyMapper;
import org.example.clients.dtos.ClientDTO;
import org.example.clients.entities.CompanyClient;
import org.example.clients.entities.IndividualClient;
import org.example.clients.mappers.CompanyClientMapper;
import org.example.clients.mappers.IndividualClientMapper;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.InvalidResourceTypeException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.shifts.dtos.ShiftDTO;
import org.example.shifts.mappers.ShiftMapper;
import org.example.users.dtos.AgencyAdminDTO;
import org.example.users.dtos.ClientUserDTO;
import org.example.users.dtos.EmployeeDTO;
import org.example.users.entities.Employee;
import org.example.users.mappers.AgencyAdminMapper;
import org.example.users.mappers.ClientUserMapper;
import org.example.users.mappers.EmployeeMapper;
import org.example.users.repositories.EmployeeRepository;
import org.example.users.services.CurrentUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/employees")
public class EmployeeDashboardController {

    private final EmployeeRepository employeeRepository;
    private final CurrentUserService currentUserService;

    public EmployeeDashboardController(EmployeeRepository employeeRepository,
                                       CurrentUserService currentUserService) {
        this.employeeRepository = employeeRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<EmployeeDTO> getEmployee(@PathVariable Long employeeId) {
        Employee employee = findAllowedEmployee(employeeId);
        return ResponseEntity.ok(EmployeeMapper.toDTO(employee));
    }

    @GetMapping("/{employeeId}/agencies")
    public ResponseEntity<List<AgencyDTO>> getEmployeeAgencies(@PathVariable Long employeeId) {
        Employee employee = findAllowedEmployee(employeeId);

        List<AgencyDTO> agencies = employee.getAgencies()
                .stream()
                .filter(agency -> !currentUserService.isAgencyAdmin() ||
                        agency.getAgencyId().equals(currentUserService.getCurrentAgencyId()))
                .map(AgencyMapper::toDTO)
                .toList();

        return ResponseEntity.ok(agencies);
    }

    @GetMapping("/{employeeId}/clients")
    public ResponseEntity<List<ClientDTO>> getEmployeeClients(@PathVariable Long employeeId) {
        Employee employee = findAllowedEmployee(employeeId);

        List<ClientDTO> clients = employee.getClients()
                .stream()
                .filter(client -> !currentUserService.isAgencyAdmin() ||
                        client.getAgencies().stream().anyMatch(agency ->
                                agency.getAgencyId().equals(currentUserService.getCurrentAgencyId())))
                .map(client -> {
                    if (client instanceof CompanyClient companyClient) {
                        return CompanyClientMapper.toDTO(companyClient);
                    }

                    if (client instanceof IndividualClient individualClient) {
                        return IndividualClientMapper.toDTO(individualClient);
                    }

                    throw new InvalidResourceTypeException("Unknown client type.");
                })
                .toList();

        return ResponseEntity.ok(clients);
    }

    @GetMapping("/{employeeId}/shifts")
    public ResponseEntity<List<ShiftDTO>> getEmployeeShifts(@PathVariable Long employeeId) {
        Employee employee = findAllowedEmployee(employeeId);

        List<ShiftDTO> shifts = employee.getShifts()
                .stream()
                .filter(shift -> !currentUserService.isAgencyAdmin() ||
                        shift.getContract() != null &&
                                shift.getContract().getAgency() != null &&
                                shift.getContract().getAgency().getAgencyId().equals(currentUserService.getCurrentAgencyId()))
                .map(ShiftMapper::toDTO)
                .toList();

        return ResponseEntity.ok(shifts);
    }

    @GetMapping("/{employeeId}/agency-admins")
    public ResponseEntity<List<AgencyAdminDTO>> getAgencyAdminsForEmployee(@PathVariable Long employeeId) {
        Employee employee = findAllowedEmployee(employeeId);

        List<AgencyAdminDTO> admins = employee.getAgencies()
                .stream()
                .filter(agency -> !currentUserService.isAgencyAdmin() ||
                        agency.getAgencyId().equals(currentUserService.getCurrentAgencyId()))
                .flatMap(agency -> agency.getAdmins().stream())
                .map(AgencyAdminMapper::toDTO)
                .toList();

        return ResponseEntity.ok(admins);
    }

    @GetMapping("/{employeeId}/client-users")
    public ResponseEntity<List<ClientUserDTO>> getClientUsersForEmployee(@PathVariable Long employeeId) {
        Employee employee = findAllowedEmployee(employeeId);

        List<ClientUserDTO> clientUsers = employee.getClients()
                .stream()
                .filter(client -> !currentUserService.isAgencyAdmin() ||
                        client.getAgencies().stream().anyMatch(agency ->
                                agency.getAgencyId().equals(currentUserService.getCurrentAgencyId())))
                .flatMap(client -> client.getClientUsers().stream())
                .map(ClientUserMapper::toDTO)
                .toList();

        return ResponseEntity.ok(clientUsers);
    }

    private Employee findAllowedEmployee(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + employeeId
                ));

        if (currentUserService.isEmployee()) {
            Long currentUserId = currentUserService.getCurrentUserId();

            if (!employee.getUserId().equals(currentUserId)) {
                throw new InvalidRequestException("You can only view your own employee dashboard.");
            }

            return employee;
        }

        if (currentUserService.isAgencyAdmin()) {
            Long currentAgencyId = currentUserService.getCurrentAgencyId();

            boolean belongsToAgency = employee.getAgencies()
                    .stream()
                    .anyMatch(agency -> agency.getAgencyId().equals(currentAgencyId));

            if (!belongsToAgency) {
                throw new InvalidRequestException("You can only view employees from your own agency.");
            }

            return employee;
        }

        throw new InvalidRequestException("You are not allowed to view this employee dashboard.");
    }
}
