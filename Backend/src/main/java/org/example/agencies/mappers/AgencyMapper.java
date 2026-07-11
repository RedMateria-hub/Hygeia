package org.example.agencies.mappers;

import org.example.agencies.dtos.AgencyCreateDTO;
import org.example.agencies.dtos.AgencyDTO;
import org.example.agencies.entities.Agency;

public class AgencyMapper {

    private AgencyMapper() {
        // Prevent instantiation
    }

    public static AgencyDTO toDTO(Agency agency) {
        if (agency == null) {
            return null;
        }

        AgencyDTO dto = new AgencyDTO();
        dto.setAgencyId(agency.getAgencyId());
        dto.setName(agency.getName());
        dto.setDomainName(agency.getDomainName());
        dto.setActive(agency.isActive());
        dto.setCreatedAt(agency.getCreatedAt());
        dto.setModifiedAt(agency.getModifiedAt());

        return dto;
    }

    public static Agency toEntity(AgencyCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        Agency agency = new Agency();
        agency.setName(dto.getName());
        agency.setDomainName(dto.getDomainName());

        // active defaults to true in the entity
        // createdAt and modifiedAt are handled by JPA lifecycle callbacks
        return agency;
    }

    public static void updateEntityFromDTO(AgencyCreateDTO dto, Agency agency) {
        if (dto == null || agency == null) {
            return;
        }

        agency.setName(dto.getName());
        agency.setDomainName(dto.getDomainName());
    }
}
