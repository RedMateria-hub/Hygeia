package org.example.clients.mappers;

import org.example.clients.dtos.IndividualClientCreateDTO;
import org.example.clients.dtos.IndividualClientDTO;
import org.example.clients.entities.IndividualClient;
import org.example.users.mappers.ClientUserMapper;

public class IndividualClientMapper {

    private IndividualClientMapper() {
        // Prevent instantiation
    }

    public static IndividualClientDTO toDTO(IndividualClient individualClient) {
        if (individualClient == null) {
            return null;
        }

        IndividualClientDTO dto = new IndividualClientDTO();

        dto.setClientId(individualClient.getClientId());
        dto.setName(individualClient.getName());
        dto.setActive(individualClient.isActive());
        dto.setCreatedAt(individualClient.getCreatedAt());
        dto.setModifiedAt(individualClient.getModifiedAt());

        dto.setAddress(individualClient.getAddress());

        return dto;
    }

    public static IndividualClient toEntity(IndividualClientCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        IndividualClient individualClient = new IndividualClient();

        individualClient.setName(dto.getName());
        individualClient.setAddress(dto.getAddress());

        return individualClient;
    }

    public static void updateEntityFromDTO(
            IndividualClientCreateDTO dto,
            IndividualClient individualClient) {

        if (dto == null || individualClient == null) {
            return;
        }

        individualClient.setName(dto.getName());
        individualClient.setAddress(dto.getAddress());

    }
}