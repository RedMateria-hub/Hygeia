package org.example.conversations.mappers;

import org.example.conversations.dtos.MessageAttachmentDTO;
import org.example.conversations.dtos.MessageCreateDTO;
import org.example.conversations.dtos.MessageDTO;
import org.example.conversations.entities.Conversation;
import org.example.conversations.entities.Message;
import org.example.users.entities.User;

public class MessageMapper {

    private MessageMapper() {
    }

    public static MessageDTO toDTO(Message message) {
        if (message == null) {
            return null;
        }

        MessageDTO dto = new MessageDTO();
        dto.setMessageId(message.getMessageId());

        if (message.getConversation() != null) {
            dto.setConversationId(message.getConversation().getConversationId());
        }

        if (message.getSender() != null) {
            dto.setSenderId(message.getSender().getUserId());
            dto.setSenderName(message.getSender().getFullName());
        }

        dto.setContent(message.getContent());
        dto.setMessageType(message.getMessageType());

        if (message.getAttachments() != null) {
            dto.setAttachments(
                    message.getAttachments()
                            .stream()
                            .map(MessageAttachmentMapper::toDTO)
                            .toList()
            );
        }

        dto.setCreatedAt(message.getCreatedAt());

        return dto;
    }

    public static Message toEntity(MessageCreateDTO dto, Conversation conversation, User sender) {
        if (dto == null) {
            return null;
        }

        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(dto.getContent());

        return message;
    }

    public static void mapCreateFields(MessageCreateDTO dto, Message message, Conversation conversation, User sender) {
        if (dto == null || message == null) {
            return;
        }

        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(dto.getContent());
    }
}
