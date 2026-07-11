package org.example.shifts.mappers;

import org.example.clients.entities.Client;
import org.example.clients.entities.CompanyClient;
import org.example.clients.entities.IndividualClient;
import org.example.contracts.entities.Contract;
import org.example.shifts.dtos.ShiftCreateDTO;
import org.example.shifts.dtos.ShiftDTO;
import org.example.shifts.entities.Shift;
import org.example.users.entities.ClientUser;
import org.example.users.entities.Employee;

public class ShiftMapper {

    private ShiftMapper() {
    }

    public static ShiftDTO toDTO(Shift shift) {
        if (shift == null) {
            return null;
        }

        ShiftDTO dto = new ShiftDTO();
        dto.setShiftId(shift.getShiftId());

        if (shift.getEmployee() != null) {
            dto.setEmployeeId(shift.getEmployee().getUserId());
            dto.setEmployeeName(buildEmployeeName(shift.getEmployee()));
        }

        if (shift.getClient() != null) {
            dto.setClientId(shift.getClient().getClientId());
            dto.setClientName(buildClientName(shift.getClient()));
        }

        if (shift.getContract() != null) {
            dto.setContractId(shift.getContract().getContractId());
        }

        dto.setAddress(shift.getAddress());
        dto.setDate(shift.getDate());
        dto.setStartTime(shift.getStartTime());
        dto.setEndTime(shift.getEndTime());
        dto.setShiftStatus(shift.getShiftStatus());
        dto.setShiftTime(shift.getShiftTime());
        dto.setPay(shift.getPay());
        dto.setDepartment(shift.getDepartment());
        dto.setCreatedAt(shift.getCreatedAt());
        dto.setModifiedAt(shift.getModifiedAt());

        return dto;
    }

    public static Shift toEntity(ShiftCreateDTO dto, Employee employee, Client client, Contract contract) {
        if (dto == null) {
            return null;
        }

        Shift shift = new Shift();
        shift.setEmployee(employee);
        shift.setClient(client);
        shift.setAddress(dto.getAddress());
        shift.setDate(dto.getDate());
        shift.setStartTime(dto.getStartTime());
        shift.setEndTime(dto.getEndTime());
        shift.setPay(dto.getPay());
        shift.setDepartment(dto.getDepartment());
        shift.setContract(contract);

        return shift;
    }

    public static void updateEntityFromDTO(ShiftCreateDTO dto, Shift shift, Employee employee, Client client,
                                           Contract contract) {
        if (dto == null || shift == null) {
            return;
        }

        shift.setEmployee(employee);
        shift.setClient(client);
        shift.setAddress(dto.getAddress());
        shift.setDate(dto.getDate());
        shift.setStartTime(dto.getStartTime());
        shift.setEndTime(dto.getEndTime());
        shift.setPay(dto.getPay());
        shift.setDepartment(dto.getDepartment());
        shift.setContract(contract);
    }

    private static String buildEmployeeName(Employee employee) {
        if (employee == null) {
            return null;
        }

        return employee.getFullName();
    }

    private static String buildClientName(Client client) {
        if (client == null) {
            return null;
        }

        return client.getName();
    }
}
