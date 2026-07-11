package org.example.conversations.mappers;

import org.example.conversations.dtos.ConversationCreateDTO;
import org.example.conversations.dtos.ConversationDTO;
import org.example.conversations.entities.Conversation;
import org.example.users.entities.User;

public class ConversationMapper {

    private ConversationMapper() {
    }

    public static ConversationDTO toDTO(Conversation conversation) {
        if (conversation == null) {
            return null;
        }

        ConversationDTO dto = new ConversationDTO();
        dto.setConversationId(conversation.getConversationId());

        if (conversation.getUser1() != null) {
            dto.setUser1Id(conversation.getUser1().getUserId());
            dto.setUser1Name(conversation.getUser1().getFullName());
        }

        if (conversation.getUser2() != null) {
            dto.setUser2Id(conversation.getUser2().getUserId());
            dto.setUser2Name(conversation.getUser2().getFullName());
        }

        dto.setCreatedAt(conversation.getCreatedAt());
        dto.setModifiedAt(conversation.getModifiedAt());

        return dto;
    }

    public static Conversation toEntity(ConversationCreateDTO dto, User user1, User user2) {
        if (dto == null) {
            return null;
        }

        Conversation conversation = new Conversation();
        conversation.setUser1(user1);
        conversation.setUser2(user2);

        return conversation;
    }

    public static void mapCreateFields(ConversationCreateDTO dto, Conversation conversation, User user1, User user2) {
        if (dto == null || conversation == null) {
            return;
        }

        conversation.setUser1(user1);
        conversation.setUser2(user2);
    }
}
