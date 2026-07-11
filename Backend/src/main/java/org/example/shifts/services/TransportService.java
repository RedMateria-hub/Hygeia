package org.example.shifts.services;

import org.example.clients.entities.Client;
import org.example.clients.repositories.ClientRepository;
import org.example.contracts.entities.Contract;
import org.example.contracts.repositories.ContractRepository;
import org.example.roles.enums.Permission;
import org.example.roles.services.PermissionService;
import org.example.exceptions.InvalidResourceTypeException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.shifts.dtos.TransportCreateDTO;
import org.example.shifts.dtos.TransportDTO;
import org.example.shifts.entities.Shift;
import org.example.shifts.entities.Transport;
import org.example.shifts.mappers.TransportMapper;
import org.example.shifts.repositories.ShiftRepository;
import org.example.users.entities.Employee;
import org.example.users.repositories.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TransportService {

    private final ShiftRepository shiftRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final ContractRepository contractRepository;
    private final PermissionService permissionService;

    public TransportService(ShiftRepository shiftRepository,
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

    @Transactional
    public TransportDTO createTransport(TransportCreateDTO dto) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.CREATE_SHIFTS);
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));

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

        Transport transport = TransportMapper.toEntity(dto, employee, client, contract);
        Transport savedTransport = (Transport) shiftRepository.save(transport);

        return TransportMapper.toDTO(savedTransport);
    }

    public List<TransportDTO> getAllTransports() {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_SHIFTS);
        return shiftRepository.findAll().stream()
                .filter(shift -> shift instanceof Transport)
                .map(shift -> (Transport) shift)
                .map(TransportMapper::toDTO)
                .collect(Collectors.toList());
    }

    public TransportDTO getTransportById(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_SHIFTS);
        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));

        if (!(shift instanceof Transport transport)) {
            throw new InvalidResourceTypeException("Shift with id " + id + " is not a transport");
        }

        return TransportMapper.toDTO(transport);
    }

    @Transactional
    public TransportDTO updateTransport(Long id, TransportCreateDTO dto) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.UPDATE_SHIFTS);
        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));

        if (!(shift instanceof Transport transport)) {
            throw new InvalidResourceTypeException("Shift with id " + id + " is not a transport");
        }

        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + dto.getClientId()));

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

        TransportMapper.updateEntityFromDTO(dto, transport, employee, client, contract);
        Transport updatedTransport = (Transport) shiftRepository.save(transport);

        return TransportMapper.toDTO(updatedTransport);
    }

    @Transactional
    public void deleteTransport(Long id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.DELETE_SHIFTS);
        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with id: " + id));

        if (!(shift instanceof Transport)) {
            throw new InvalidResourceTypeException("Shift with id " + id + " is not a transport");
        }

        shiftRepository.delete(shift);
    }
}
