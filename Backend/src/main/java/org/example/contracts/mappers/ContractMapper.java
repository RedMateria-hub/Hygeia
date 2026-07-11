package org.example.contracts.mappers;

import org.example.contracts.dtos.ContractCreateDTO;
import org.example.contracts.dtos.ContractDTO;
import org.example.contracts.entities.Contract;

public class ContractMapper {

    private ContractMapper() {
    }

    public static ContractDTO toDTO(Contract contract) {
        if (contract == null) {
            return null;
        }

        ContractDTO dto = new ContractDTO();
        dto.setContractId(contract.getContractId());

        if (contract.getAgency() != null) {
            dto.setAgencyId(contract.getAgency().getAgencyId());
            dto.setAgencyName(contract.getAgency().getName());
        }

        if (contract.getClient() != null) {
            dto.setClientId(contract.getClient().getClientId());
            dto.setClientName(contract.getClient().getName());
        }

        if (contract.getEmployee() != null) {
            dto.setEmployeeId(contract.getEmployee().getUserId());
            dto.setEmployeeName(contract.getEmployee().getFullName());
        }

        dto.setAgencyPercentage(contract.getAgencyPercentage());
        dto.setStartDate(contract.getStartDate());
        dto.setEndDate(contract.getEndDate());
        dto.setActive(contract.isActive());
        dto.setCreatedAt(contract.getCreatedAt());

        return dto;
    }

    public static void mapCreateFields(ContractCreateDTO dto, Contract contract) {
        if (dto == null || contract == null) {
            return;
        }

        contract.setAgencyPercentage(dto.getAgencyPercentage());
        contract.setStartDate(dto.getStartDate());
        contract.setEndDate(dto.getEndDate());
    }
}
