package org.example.users.services;

import org.example.clients.entities.Client;
import org.example.clients.repositories.ClientRepository;
import org.example.common.FileLogger;
import org.example.common.FileStorageService;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.shifts.entities.Shift;
import org.example.roles.enums.Permission;
import org.example.roles.services.PermissionService;
import org.example.shifts.repositories.ShiftRepository;
import org.example.users.dtos.EmployeeCreateDTO;
import org.example.users.dtos.EmployeeDTO;
import org.example.users.entities.Employee;
import org.example.users.mappers.EmployeeMapper;
import org.example.users.repositories.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.example.agencies.entities.Agency; // Corrected import
import org.example.agencies.repositories.AgencyRepository; // Corrected import
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ShiftRepository shiftRepository;
    private final AgencyRepository agencyRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileLogger fileLogger;
    private final FileStorageService fileStorageService;
    private final ClientRepository clientRepository;
    private final CurrentUserService currentUserService;
    private final PermissionService permissionService;

    public EmployeeService(EmployeeRepository employeeRepository, ShiftRepository shiftRepository,
                           AgencyRepository agencyRepository,
                           PasswordEncoder passwordEncoder, FileLogger fileLogger,
                           FileStorageService fileStorageService, ClientRepository clientRepository,
                           CurrentUserService currentUserService, PermissionService permissionService) {
        this.employeeRepository = employeeRepository;
        this.shiftRepository = shiftRepository;
        this.agencyRepository = agencyRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileLogger = fileLogger;
        this.fileStorageService = fileStorageService;
        this.clientRepository = clientRepository;
        this.currentUserService = currentUserService;
        this.permissionService = permissionService;
    }

    public List<EmployeeDTO> getAllEmployees() {
        if (currentUserService.isAgencyAdmin()) {
            permissionService.require(Permission.VIEW_EMPLOYEES);
            Long agencyId = currentUserService.getCurrentAgencyId();

            return employeeRepository.findByAgencies_AgencyId(agencyId)
                    .stream()
                    .map(EmployeeMapper::toDTO)
                    .toList();
        }

        if (currentUserService.isEmployee()) {
            Employee employee = currentUserService.getCurrentEmployee();
            return List.of(EmployeeMapper.toDTO(employee));
        }

        throw new InvalidRequestException("You are not allowed to view employees.");
    }

    public EmployeeDTO getEmployeeById(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_EMPLOYEES);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        ensureCurrentUserIsEmployeeOrAgencyAdminForEmployee(employee);

        fileLogger.log("employee.log", "GET", "Employee ID=" + id);

        return EmployeeMapper.toDTO(employee);
    }

    @Transactional
    public EmployeeDTO createEmployee(EmployeeCreateDTO dto) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.ADD_EMPLOYEES);
        Employee employee = EmployeeMapper.toEntity(dto);

        employee.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        Employee savedEmployee = employeeRepository.save(employee);

        fileLogger.log("employee.log", "CREATE",
                "Employee ID=" + savedEmployee.getUserId());

        return EmployeeMapper.toDTO(savedEmployee);
    }

    @Transactional
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO dto) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_EMPLOYEES);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        ensureCurrentUserIsEmployeeOrAgencyAdminForEmployee(employee);

        EmployeeMapper.updateEntityFromDTO(dto, employee);

        Employee updatedEmployee = employeeRepository.save(employee);

        fileLogger.log("employee.log", "UPDATE",
                "Employee ID=" + updatedEmployee.getUserId());

        return EmployeeMapper.toDTO(updatedEmployee);
    }

    @Transactional
    public void deleteEmployee(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.REMOVE_EMPLOYEES);
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }

        fileLogger.log("employee.log", "DELETE", "Employee ID=" + id);

        employeeRepository.deleteById(id);
    }

    @Transactional
    public EmployeeDTO addShiftToEmployee(Long employeeId, Long shiftId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_EMPLOYEES);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + shiftId));

        if (shift.getEmployee() != null) {
            if (shift.getEmployee().getUserId().equals(employeeId)) {
                throw new InvalidRequestException("Employee already has this shift.");
            }

            throw new InvalidRequestException("Shift already has another employee.");
        }

        employee.addShift(shift);

        Employee savedEmployee = employeeRepository.save(employee);

        fileLogger.log("employee.log", "ADD_SHIFT_TO_EMPLOYEE",
                "Employee ID=" + savedEmployee.getUserId() + " Shift ID=" + shiftId);

        return EmployeeMapper.toDTO(savedEmployee);
    }

    @Transactional
    public EmployeeDTO removeShiftFromEmployee(Long employeeId, Long shiftId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_EMPLOYEES);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + shiftId));

        if (!employee.getShifts().contains(shift)) {
            throw new IllegalArgumentException("Shift with id " + shiftId + " is not assigned to employee with id " + employeeId);
        }

        employee.removeShift(shift);

        Employee savedEmployee = employeeRepository.save(employee);

        fileLogger.log("employee.log", "REMOVE_SHIFT_FROM_EMPLOYEE",
                "Employee ID=" + savedEmployee.getUserId() + " Shift ID=" + shiftId);

        return EmployeeMapper.toDTO(savedEmployee);
    }

    @Transactional
    public EmployeeDTO addClientToEmployee(Long employeeId, Long clientId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_EMPLOYEES);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        if (employee.getClients().contains(client)) {
            throw new IllegalArgumentException("Client with id " + clientId + " is already assigned to employee.");
        }

        employee.addClient(client);
        Employee savedEmployee = employeeRepository.save(employee);

        fileLogger.log("employee.log", "ADD_CLIENT_TO_EMPLOYEE",
                "Employee ID=" + savedEmployee.getUserId() + " Client ID=" + clientId);

        return EmployeeMapper.toDTO(savedEmployee);
    }

    @Transactional
    public EmployeeDTO removeClientFromEmployee(Long employeeId, Long clientId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_EMPLOYEES);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        if  (!employee.getClients().contains(client)) {
            throw new IllegalArgumentException("Client with id " + clientId + " is not assigned to employee.");
        }

        employee.removeClient(client);
        Employee savedEmployee = employeeRepository.save(employee);

        fileLogger.log("employee.log", "REMOVE_CLIENT_FROM_EMPLOYEE",
                "Employee ID=" + savedEmployee.getUserId() + " Client ID=" + clientId);

        return EmployeeMapper.toDTO(savedEmployee);
    }

    @Transactional
    public EmployeeDTO addAgencyToEmployee(Long employeeId, Long agencyId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.ADD_EMPLOYEES);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        if  (employee.getAgencies().contains(agency)) {
            throw new IllegalArgumentException("Agency with id " + agencyId + " is already assigned to employee.");
        }

        employee.addAgency(agency);
        Employee savedEmployee = employeeRepository.save(employee);

        fileLogger.log("employee.log", "ADD_AGENCY_TO_EMPLOYEE",
                "Employee ID=" + savedEmployee.getUserId() + " Agency ID=" + agencyId);

        return EmployeeMapper.toDTO(savedEmployee);
    }

    @Transactional
    public EmployeeDTO removeAgencyFromEmployee(Long employeeId, Long agencyId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.REMOVE_EMPLOYEES);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency not found with id: " + agencyId));

        if  (!employee.getAgencies().contains(agency)) {
            throw new IllegalArgumentException("Agency with id " + agencyId + " is not assigned to employee.");
        }

        employee.removeAgency(agency);
        Employee savedEmployee = employeeRepository.save(employee);

        fileLogger.log("employee.log", "REMOVE_AGENCY_FROM_EMPLOYEE",
                "Employee ID=" + savedEmployee.getUserId() + " Agency ID=" + agencyId);

        return EmployeeMapper.toDTO(savedEmployee);
    }

    @Transactional
    public void resetPassword(Long employeeId, String newPassword) {
        Long currentUserId = currentUserService.getCurrentUserId();

        if (!currentUserId.equals(employeeId)) {
            throw new InvalidRequestException("You can only reset your own password.");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        employee.setPasswordHash(passwordEncoder.encode(newPassword));
        employeeRepository.save(employee);
    }

    @Transactional
    public EmployeeDTO uploadProfilePicture(Long employeeId, MultipartFile file) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        ensureCurrentUserIsEmployeeOrAgencyAdminForEmployee(employee);

        if (file.isEmpty()) {
            throw new InvalidRequestException("Profile picture cannot be empty");
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidRequestException("Only image files are allowed");
        }

        String fileUrl = fileStorageService.storeProfilePicture(file, employeeId);

        employee.setProfilePictureUrl(fileUrl);
        employee.setProfilePictureFilename(file.getOriginalFilename());
        employee.setProfilePictureContentType(contentType);

        Employee savedEmployee = employeeRepository.save(employee);

        return EmployeeMapper.toDTO(savedEmployee);
    }

    private void ensureCurrentUserIsEmployeeOrAgencyAdminForEmployee(Employee employee) {
        if (currentUserService.isEmployee()) {
            Long currentUserId = currentUserService.getCurrentUserId();

            if (!employee.getUserId().equals(currentUserId)) {
                throw new InvalidRequestException("You can only manage your own employee profile.");
            }

            return;
        }

        if (currentUserService.isAgencyAdmin()) {
            Long agencyId = currentUserService.getCurrentAgencyId();

            boolean belongsToAgency = employee.getAgencies()
                    .stream()
                    .anyMatch(agency -> agency.getAgencyId().equals(agencyId));

            if (!belongsToAgency) {
                throw new InvalidRequestException("You can only manage employees from your own agency.");
            }

            return;
        }

        throw new InvalidRequestException("You are not allowed to manage this employee.");
    }
}