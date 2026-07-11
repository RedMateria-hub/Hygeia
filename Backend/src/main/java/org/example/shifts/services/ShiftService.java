package org.example.shifts.services;

import org.example.clients.entities.Client;
import org.example.clients.repositories.ClientRepository;
import org.example.contracts.repositories.ContractRepository;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.roles.enums.Permission;
import org.example.roles.services.PermissionService;
import org.example.shifts.dtos.ShiftCreateDTO;
import org.example.shifts.dtos.ShiftDTO;
import org.example.shifts.entities.Shift;
import org.example.shifts.enums.ShiftStatus;
import org.example.shifts.mappers.ShiftMapper;
import org.example.shifts.repositories.ShiftRepository;
import org.example.users.entities.Employee;
import org.example.users.repositories.EmployeeRepository;
import org.example.users.services.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final ContractRepository contractRepository;
    private final CurrentUserService currentUserService;
    private final PermissionService permissionService;

    public ShiftService(ShiftRepository shiftRepository,
                        EmployeeRepository employeeRepository,
                        ClientRepository clientRepository,
                        ContractRepository contractRepository,
                        CurrentUserService currentUserService,
                        PermissionService permissionService) {
        this.shiftRepository = shiftRepository;
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.contractRepository = contractRepository;
        this.currentUserService  = currentUserService;
        this.permissionService = permissionService;
    }

    public List<ShiftDTO> getAllShifts() {
        if (currentUserService.isAgencyAdmin()) {
            permissionService.require(Permission.VIEW_SHIFTS);
            Long agencyId = currentUserService.getCurrentAgencyId();

            return shiftRepository.findByClient_Agencies_AgencyId(agencyId)
                    .stream()
                    .map(ShiftMapper::toDTO)
                    .collect(Collectors.toList());
        }

        if (currentUserService.isClientUser()) {
            Long clientId = currentUserService.getCurrentClientId();

            return shiftRepository.findByClient_ClientId(clientId)
                    .stream()
                    .map(ShiftMapper::toDTO)
                    .collect(Collectors.toList());
        }

        if (currentUserService.isEmployee()) {
            Long employeeId = currentUserService.getCurrentUserId();

            return shiftRepository.findByEmployee_UserId(employeeId)
                    .stream()
                    .map(ShiftMapper::toDTO)
                    .collect(Collectors.toList());
        }

        throw new InvalidRequestException("Unsupported user type.");
    }

    public ShiftDTO getShiftById(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_SHIFTS);
        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));

        ensureCurrentUserCanAccessShift(shift);

        return ShiftMapper.toDTO(shift);
    }

    @Transactional
    public ShiftDTO createShift(ShiftCreateDTO dto) {
        Client client;

        if (currentUserService.isClientUser()) {
            Long currentClientId = currentUserService.getCurrentClientId();

            client = clientRepository.findById(currentClientId)
                    .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + currentClientId));

            if (dto.getEmployeeId() != null) {
                throw new InvalidRequestException("Clients cannot assign employees directly.");
            }
        } else if (currentUserService.isAgencyAdmin()) {
            permissionService.require(Permission.CREATE_SHIFTS);
            client = clientRepository.findById(dto.getClientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));
            ensureCurrentAgencyCanAccessClient(client);
        } else {
            throw new InvalidRequestException("Employees cannot create shifts.");
        }

        Employee employee = null;
        if (dto.getEmployeeId() != null) {
            employee = employeeRepository.findById(dto.getEmployeeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + dto.getEmployeeId()));

            if (currentUserService.isAgencyAdmin()) {
                ensureCurrentAgencyCanAccessEmployee(employee);
            }
        }

        validateShiftTimes(dto.getStartTime(), dto.getEndTime());
        validatePay(dto.getPay());

        // Shifts are intentionally created without contracts. Any contractId sent by the frontend/API is ignored.
        Shift shift = ShiftMapper.toEntity(dto, employee, client, null);

        if (currentUserService.isClientUser()) {
            shift.setShiftStatus(ShiftStatus.Pending);
            shift.setEmployee(null);
        }

        Shift savedShift = shiftRepository.save(shift);

        return ShiftMapper.toDTO(savedShift);
    }

    @Transactional
    public ShiftDTO updateShift(Long id, ShiftCreateDTO dto) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_SHIFTS);
        Shift existingShift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));

        ensureCurrentUserCanAccessShift(existingShift);

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));

        Employee employee = null;
        if (dto.getEmployeeId() != null) {
            employee = employeeRepository.findById(dto.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException(
                            "Employee not found with id: " + dto.getEmployeeId()));
        }

        validateShiftTimes(dto.getStartTime(), dto.getEndTime());
        validatePay(dto.getPay());

        // Shifts do not use contracts anymore, so updates also keep the contract null.
        ShiftMapper.updateEntityFromDTO(dto, existingShift, employee, client, null);
        Shift updatedShift = shiftRepository.save(existingShift);

        return ShiftMapper.toDTO(updatedShift);
    }

    @Transactional
    public void deleteShift(Long id) {
        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));

        ensureCurrentUserCanAccessShift(shift);

        if (!currentUserService.isAgencyAdmin()) {
            throw new InvalidRequestException("Only agency admins can delete shifts.");
        }

        permissionService.require(Permission.DELETE_SHIFTS);

        shiftRepository.delete(shift);
    }

    private void validateShiftTimes(java.time.LocalTime startTime, java.time.LocalTime endTime) {
        if (startTime == null || endTime == null) {
            throw new InvalidRequestException("Start time and end time must not be null.");
        }

        if (!endTime.isAfter(startTime)) {
            throw new InvalidRequestException("End time must be after start time.");
        }
    }

    private void validatePay(java.math.BigDecimal pay) {
        if (pay != null && pay.compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new InvalidRequestException("Pay cannot be negative.");
        }
    }

    @Transactional
    public ShiftDTO updateShiftStatus(Long shiftId, ShiftStatus newStatus) {
        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shift not found with id: " + shiftId));

        ensureCurrentUserCanAccessShift(shift);

        if (currentUserService.isAgencyAdmin()) {
            permissionService.require(Permission.UPDATE_SHIFTS);
            shift.setShiftStatus(newStatus);
        } else if (currentUserService.isEmployee()) {
            Long employeeId = currentUserService.getCurrentUserId();

            if (shift.getEmployee() == null ||
                    !shift.getEmployee().getUserId().equals(employeeId)) {
                throw new InvalidRequestException("You can only update your own assigned shifts.");
            }

            if (newStatus != ShiftStatus.Completed) {
                throw new InvalidRequestException("Employees can only mark shifts as completed.");
            }

            shift.setShiftStatus(newStatus);
        } else {
            throw new InvalidRequestException("You are not allowed to update shift status.");
        }

        Shift updatedShift = shiftRepository.save(shift);

        return ShiftMapper.toDTO(updatedShift);
    }

    @Transactional
    public ShiftDTO assignEmployeeToShift(Long shiftId, Long employeeId) {
        permissionService.require(Permission.UPDATE_SHIFTS);
        Long agencyId = currentUserService.getCurrentAgencyId();

        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shift not found with id: " + shiftId
                ));

        ensureCurrentAgencyCanAccessClient(shift.getClient());

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + employeeId
                ));

        ensureCurrentAgencyCanAccessEmployee(employee);

        Client shiftClient = shift.getClient();
        if (shiftClient == null) {
            throw new InvalidRequestException("Shift client is required.");
        }

        // Assigning a shift also creates the client-employee association.
        // Client owns the many-to-many join table, and addEmployee keeps both sides in sync.
        shiftClient.addEmployee(employee);

        shift.setEmployee(employee);
        shift.setShiftStatus(ShiftStatus.Confirmed);

        Shift updatedShift = shiftRepository.save(shift);

        return ShiftMapper.toDTO(updatedShift);
    }

    private void ensureCurrentUserCanAccessShift(Shift shift) {
        if (currentUserService.isAgencyAdmin()) {
            ensureCurrentAgencyCanAccessClient(shift.getClient());

            return;
        }

        if (currentUserService.isClientUser()) {
            Long clientId = currentUserService.getCurrentClientId();

            if (shift.getClient() == null ||
                    !shift.getClient().getClientId().equals(clientId)) {
                throw new InvalidRequestException("You can only access your own client's shifts.");
            }

            return;
        }

        if (currentUserService.isEmployee()) {
            Long employeeId = currentUserService.getCurrentUserId();

            if (shift.getEmployee() == null ||
                    !shift.getEmployee().getUserId().equals(employeeId)) {
                throw new InvalidRequestException("You can only access your own assigned shifts.");
            }

            return;
        }

        throw new InvalidRequestException("Unsupported user type.");
    }

    private void ensureCurrentAgencyCanAccessClient(Client client) {
        if (client == null) {
            throw new InvalidRequestException("Shift client is required.");
        }

        Long agencyId = currentUserService.getCurrentAgencyId();

        boolean belongsToAgency = client.getAgencies() != null &&
                client.getAgencies().stream()
                        .anyMatch(agency -> agency.getAgencyId().equals(agencyId));

        if (!belongsToAgency) {
            throw new InvalidRequestException("You can only access shifts for clients associated with your agency.");
        }
    }

    private void ensureCurrentAgencyCanAccessEmployee(Employee employee) {
        if (employee == null) {
            throw new InvalidRequestException("Employee is required.");
        }

        Long agencyId = currentUserService.getCurrentAgencyId();

        boolean belongsToAgency = employee.getAgencies() != null &&
                employee.getAgencies().stream()
                        .anyMatch(agency -> agency.getAgencyId().equals(agencyId));

        if (!belongsToAgency) {
            throw new InvalidRequestException("Employee does not belong to your agency.");
        }
    }
}
