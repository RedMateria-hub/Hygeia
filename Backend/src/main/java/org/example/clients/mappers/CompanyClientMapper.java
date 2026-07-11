package org.example.clients.mappers;

import org.example.clients.dtos.CompanyClientCreateDTO;
import org.example.clients.dtos.CompanyClientDTO;
import org.example.clients.entities.CompanyClient;

public class CompanyClientMapper {

    private CompanyClientMapper() {
        // Prevent instantiation
    }

    public static CompanyClientDTO toDTO(CompanyClient companyClient) {
        if (companyClient == null) {
            return null;
        }

        CompanyClientDTO dto = new CompanyClientDTO(
                companyClient.getClientId(),
                companyClient.getName(),
                companyClient.isActive(),
                companyClient.getCreatedAt(),
                companyClient.getModifiedAt(),
                companyClient.getAddresses()
        );

        return dto;
    }

    public static CompanyClient toEntity(CompanyClientCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        CompanyClient entity = new CompanyClient();

        entity.setName(dto.getName());

        if (dto.getAddresses() != null) {
            dto.getAddresses().forEach(entity::addAddress);
        }

        return entity;
    }

    public static void updateEntityFromDTO(CompanyClientCreateDTO dto, CompanyClient entity) {
        if (dto == null || entity == null) {
            return;
        }

        entity.setName(dto.getName());
        entity.getAddresses().clear();

        if (dto.getAddresses() != null) {
            dto.getAddresses().forEach(entity::addAddress);
        }
    }
}
