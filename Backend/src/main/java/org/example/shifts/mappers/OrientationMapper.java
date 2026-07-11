package org.example.shifts.mappers;

import org.example.clients.entities.Client;
import org.example.contracts.entities.Contract;
import org.example.shifts.dtos.OrientationCreateDTO;
import org.example.shifts.dtos.OrientationDTO;
import org.example.shifts.dtos.ShiftDTO;
import org.example.shifts.entities.Orientation;
import org.example.users.entities.Employee;

public class OrientationMapper {

    private OrientationMapper() {
        // Prevent instantiation
    }

    public static OrientationDTO toDTO(Orientation orientation) {
        if (orientation == null) {
            return null;
        }

        // Map base Shift fields
        ShiftDTO baseDTO = ShiftMapper.toDTO(orientation);

        OrientationDTO dto = new OrientationDTO();

        // Copy base fields
        dto.setShiftId(baseDTO.getShiftId());
        dto.setEmployeeId(baseDTO.getEmployeeId());
        dto.setEmployeeName(baseDTO.getEmployeeName());
        dto.setClientId(baseDTO.getClientId());
        dto.setClientName(baseDTO.getClientName());
        dto.setAddress(baseDTO.getAddress());
        dto.setDate(baseDTO.getDate());
        dto.setStartTime(baseDTO.getStartTime());
        dto.setEndTime(baseDTO.getEndTime());
        dto.setShiftStatus(baseDTO.getShiftStatus());
        dto.setShiftTime(baseDTO.getShiftTime());
        dto.setPay(baseDTO.getPay());
        dto.setDepartment(baseDTO.getDepartment());
        dto.setContractId(baseDTO.getContractId());
        dto.setCreatedAt(baseDTO.getCreatedAt());
        dto.setModifiedAt(baseDTO.getModifiedAt());

        // Orientation-specific fields
        dto.setTrainer(orientation.getTrainer());
        dto.setFee(orientation.getFee());

        return dto;
    }

    public static Orientation toEntity(OrientationCreateDTO dto, Employee employee, Client client,
                                       Contract contract) {
        if (dto == null) {
            return null;
        }

        Orientation orientation = new Orientation();

        // Map base Shift fields
        ShiftMapper.updateEntityFromDTO(dto, orientation, employee, client, contract);

        // Orientation-specific fields
        orientation.setTrainer(dto.getTrainer());
        orientation.setFee(dto.getFee());

        return orientation;
    }

    public static void updateEntityFromDTO(OrientationCreateDTO dto, Orientation entity, Employee employee,
                                           Client client, Contract contract) {
        if (dto == null || entity == null) {
            return;
        }

        // Map base Shift fields
        ShiftMapper.updateEntityFromDTO(dto, entity, employee, client, contract);

        // Orientation-specific fields
        entity.setTrainer(dto.getTrainer());
        entity.setFee(dto.getFee());
    }
}
