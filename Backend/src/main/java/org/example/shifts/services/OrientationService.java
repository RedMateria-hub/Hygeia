package org.example.shifts.services;

import org.example.clients.entities.Client;
import org.example.clients.repositories.ClientRepository;
import org.example.contracts.entities.Contract;
import org.example.contracts.repositories.ContractRepository;
import org.example.roles.enums.Permission;
import org.example.roles.services.PermissionService;
import org.example.exceptions.InvalidResourceTypeException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.shifts.dtos.OrientationCreateDTO;
import org.example.shifts.dtos.OrientationDTO;
import org.example.shifts.entities.Orientation;
import org.example.shifts.entities.Shift;
import org.example.shifts.mappers.OrientationMapper;
import org.example.shifts.repositories.ShiftRepository;
import org.example.users.entities.Employee;
import org.example.users.repositories.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrientationService {

    private final ShiftRepository shiftRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final ContractRepository contractRepository;
    private final PermissionService permissionService;

    public OrientationService(ShiftRepository shiftRepository,
                              EmployeeRepository employeeRepository,
                              ClientRepository clientRepository,
                              ContractRepository contractRepository,
                              PermissionService permissionService) {
        this.shiftRepository = shiftRepository;
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.contractRepository = contractRepository;
        this.permissionService = permissionService;
    }

    public List<OrientationDTO> getAllOrientations() {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_SHIFTS);
        return shiftRepository.findAll().stream()
                .filter(shift -> shift instanceof Orientation)
                .map(shift -> (Orientation) shift)
                .map(OrientationMapper::toDTO)
                .toList();
    }

    public OrientationDTO getOrientationById(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_SHIFTS);
        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orientation not found with id: " + id));

        if (!(shift instanceof Orientation orientation)) {
            throw new InvalidResourceTypeException("Shift with id " + id + " is not an orientation");
        }

        return OrientationMapper.toDTO(orientation);
    }

    @Transactional
    public OrientationDTO createOrientation(OrientationCreateDTO dto) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.CREATE_SHIFTS);
        //Employee employee = employeeRepository.findById(dto.getEmployeeId())
        //        .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + dto.getEmployeeId()));

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));

        //Contract contract = contractRepository.findById(dto.getContractId())
        //        .orElseThrow(() -> new ResourceNotFoundException("Contract not found with id: " + dto.getContractId()));

        Employee employee = null;
        if (dto.getEmployeeId() != null) {
            employee = employeeRepository.findById(dto.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException(
                            "Employee not found with id: " + dto.getEmployeeId()));
        }

        Contract contract = null;
        if (dto.getContractId() != null) {
            contract = contractRepository.findById(dto.getContractId())
                    .orElseThrow(() -> new RuntimeException(
                            "Contract not found with id: " + dto.getContractId()));
        }

        Orientation orientation = OrientationMapper.toEntity(dto, employee, client, contract);
        Orientation savedOrientation = (Orientation) shiftRepository.save(orientation);

        return OrientationMapper.toDTO(savedOrientation);
    }

    @Transactional
    public OrientationDTO updateOrientation(Long id, OrientationCreateDTO dto) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_SHIFTS);
        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orientation not found with id: " + id));

        if (!(shift instanceof Orientation orientation)) {
            throw new InvalidResourceTypeException("Shift with id " + id + " is not an orientation");
        }

        //Employee employee = employeeRepository.findById(dto.getEmployeeId())
        //        .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + dto.getEmployeeId()));

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));

        //Contract contract = contractRepository.findById(dto.getContractId())
        //        .orElseThrow(() -> new ResourceNotFoundException("Contract not found with id: " + dto.getContractId()));

        Employee employee = null;
        if (dto.getEmployeeId() != null) {
            employee = employeeRepository.findById(dto.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException(
                            "Employee not found with id: " + dto.getEmployeeId()));
        }

        Contract contract = null;
        if (dto.getContractId() != null) {
            contract = contractRepository.findById(dto.getContractId())
                    .orElseThrow(() -> new RuntimeException(
                            "Contract not found with id: " + dto.getContractId()));
        }

        OrientationMapper.updateEntityFromDTO(dto, orientation, employee, client, contract);
        Orientation updatedOrientation = (Orientation) shiftRepository.save(orientation);

        return OrientationMapper.toDTO(updatedOrientation);
    }

    @Transactional
    public void deleteOrientation(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.DELETE_SHIFTS);
        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orientation not found with id: " + id));

        if (!(shift instanceof Orientation)) {
            throw new InvalidResourceTypeException("Shift with id " + id + " is not an orientation");
        }

        shiftRepository.deleteById(id);
    }
}
