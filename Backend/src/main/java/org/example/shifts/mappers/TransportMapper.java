package org.example.shifts.mappers;

import org.example.clients.entities.Client;
import org.example.contracts.entities.Contract;
import org.example.shifts.dtos.ShiftDTO;
import org.example.shifts.dtos.TransportCreateDTO;
import org.example.shifts.dtos.TransportDTO;
import org.example.shifts.entities.Transport;
import org.example.users.entities.Employee;

public class TransportMapper {

    private TransportMapper() {
    }

    public static TransportDTO toDTO(Transport transport) {
        if (transport == null) {
            return null;
        }

        ShiftDTO shiftDTO = ShiftMapper.toDTO(transport);

        TransportDTO dto = new TransportDTO();
        dto.setShiftId(shiftDTO.getShiftId());
        dto.setEmployeeId(shiftDTO.getEmployeeId());
        dto.setEmployeeName(shiftDTO.getEmployeeName());
        dto.setClientId(shiftDTO.getClientId());
        dto.setClientName(shiftDTO.getClientName());
        dto.setAddress(shiftDTO.getAddress());
        dto.setDate(shiftDTO.getDate());
        dto.setStartTime(shiftDTO.getStartTime());
        dto.setEndTime(shiftDTO.getEndTime());
        dto.setShiftStatus(shiftDTO.getShiftStatus());
        dto.setShiftTime(shiftDTO.getShiftTime());
        dto.setPay(shiftDTO.getPay());
        dto.setDepartment(shiftDTO.getDepartment());
        dto.setContractId(shiftDTO.getContractId());
        dto.setCreatedAt(shiftDTO.getCreatedAt());
        dto.setModifiedAt(shiftDTO.getModifiedAt());

        dto.setStartLocation(transport.getStartLocation());
        dto.setEndLocation(transport.getEndLocation());
        dto.setDistance(transport.getDistance());
        dto.setPatient(transport.getPatient());

        return dto;
    }

    public static Transport toEntity(TransportCreateDTO dto, Employee employee, Client client, Contract contract) {
        if (dto == null) {
            return null;
        }

        Transport transport = new Transport();
        transport.setEmployee(employee);
        transport.setClient(client);
        transport.setAddress(dto.getAddress());
        transport.setDate(dto.getDate());
        transport.setStartTime(dto.getStartTime());
        transport.setEndTime(dto.getEndTime());
        transport.setPay(dto.getPay());
        transport.setDepartment(dto.getDepartment());
        transport.setContract(contract);
        transport.setStartLocation(dto.getStartLocation());
        transport.setEndLocation(dto.getEndLocation());
        transport.setDistance(dto.getDistance());
        transport.setPatient(dto.getPatient());

        return transport;
    }

    public static void updateEntityFromDTO(TransportCreateDTO dto, Transport transport, Employee employee,
                                           Client client, Contract contract) {
        if (dto == null || transport == null) {
            return;
        }

        transport.setEmployee(employee);
        transport.setClient(client);
        transport.setAddress(dto.getAddress());
        transport.setDate(dto.getDate());
        transport.setStartTime(dto.getStartTime());
        transport.setEndTime(dto.getEndTime());
        transport.setPay(dto.getPay());
        transport.setDepartment(dto.getDepartment());
        transport.setContract(contract);
        transport.setStartLocation(dto.getStartLocation());
        transport.setEndLocation(dto.getEndLocation());
        transport.setDistance(dto.getDistance());
        transport.setPatient(dto.getPatient());
    }
}
