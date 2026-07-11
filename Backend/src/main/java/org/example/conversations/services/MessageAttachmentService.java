package org.example.conversations.services;

import org.example.common.FileStorageService;
import org.example.conversations.dtos.MessageAttachmentDTO;
import org.example.conversations.entities.MessageAttachment;
import org.example.conversations.mappers.MessageAttachmentMapper;
import org.example.conversations.repositories.MessageAttachmentRepository;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.users.services.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MessageAttachmentService {

    private final MessageAttachmentRepository messageAttachmentRepository;
    private final FileStorageService fileStorageService;
    private final CurrentUserService currentUserService;

    public MessageAttachmentService(MessageAttachmentRepository messageAttachmentRepository,
                                    FileStorageService fileStorageService,
                                    CurrentUserService currentUserService) {
        this.messageAttachmentRepository = messageAttachmentRepository;
        this.fileStorageService = fileStorageService;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public MessageAttachment getAttachmentEntity(Long attachmentId) {
        MessageAttachment attachment = messageAttachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attachment not found with id: " + attachmentId));

        ensureCurrentUserCanAccessAttachment(attachment);

        return attachment;
    }

    @Transactional(readOnly = true)
    public MessageAttachmentDTO getAttachmentById(Long attachmentId) {
        MessageAttachment attachment = getAttachmentEntity(attachmentId);
        return MessageAttachmentMapper.toDTO(attachment);
    }

    @Transactional(readOnly = true)
    public byte[] downloadAttachment(Long attachmentId) {
        MessageAttachment attachment = getAttachmentEntity(attachmentId);
        return fileStorageService.loadAndDecryptFile(attachment.getStoredFileName());
    }

    public void deleteAttachment(Long attachmentId) {
        MessageAttachment attachment = getAttachmentEntity(attachmentId);

        fileStorageService.deleteFile(attachment.getStoredFileName());
        messageAttachmentRepository.delete(attachment);
    }

    private void ensureCurrentUserCanAccessAttachment(MessageAttachment attachment) {
        Long currentUserId = currentUserService.getCurrentUserId();

        if (attachment.getMessage() == null ||
                attachment.getMessage().getConversation() == null ||
                !attachment.getMessage().getConversation().hasUser(currentUserId)) {
            throw new InvalidRequestException("You can only access attachments from your own conversations.");
        }
    }
}