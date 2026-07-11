package org.example.conversations.mappers;

import org.example.conversations.dtos.MessageAttachmentDTO;
import org.example.conversations.entities.MessageAttachment;

public class MessageAttachmentMapper {

    private MessageAttachmentMapper() {
    }

    public static MessageAttachmentDTO toDTO(MessageAttachment attachment) {
        if (attachment == null) {
            return null;
        }

        MessageAttachmentDTO dto = new MessageAttachmentDTO();
        dto.setAttachmentId(attachment.getAttachmentId());
        dto.setOriginalFileName(attachment.getOriginalFileName());
        dto.setContentType(attachment.getContentType());
        dto.setFileSize(attachment.getFileSize());

        dto.setFileUrl("/api/conversations/attachments/"
                + attachment.getAttachmentId()
                + "/download");

        return dto;
    }
}