package org.example.conversations.services;

import org.example.common.FileStorageService;
import org.example.conversations.dtos.MessageCreateDTO;
import org.example.conversations.dtos.MessageDTO;
import org.example.conversations.entities.Conversation;
import org.example.conversations.entities.Message;
import org.example.conversations.entities.MessageAttachment;
import org.example.conversations.enums.MessageType;
import org.example.conversations.mappers.MessageMapper;
import org.example.conversations.repositories.*;
import org.example.roles.enums.Permission;
import org.example.roles.services.PermissionService;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.users.entities.User;
import org.example.users.repositories.UserRepository;
import org.example.users.services.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final CurrentUserService currentUserService;
    private final PermissionService permissionService;

    public MessageService(MessageRepository messageRepository,
                          ConversationRepository conversationRepository,
                          UserRepository userRepository,
                          FileStorageService fileStorageService,
                          CurrentUserService currentUserService,
                          PermissionService permissionService) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.currentUserService = currentUserService;
        this.permissionService = permissionService;
    }

    public MessageDTO createMessage(MessageCreateDTO dto) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.SEND_MESSAGES);
        if (dto == null) {
            throw new InvalidRequestException("Message data must not be null.");
        }

        if (dto.getConversationId() == null) {
            throw new InvalidRequestException("Conversation ID must not be null.");
        }

        if (dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            throw new InvalidRequestException("Message content must not be empty.");
        }

        User sender = currentUserService.getCurrentUser();

        Conversation conversation = conversationRepository.findById(dto.getConversationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Conversation not found with id: " + dto.getConversationId()));

        if (!conversation.hasUser(sender.getUserId())) {
            throw new InvalidRequestException("You can only send messages in your own conversations.");
        }

        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(dto.getContent().trim());
        message.setMessageType(MessageType.TEXT);

        Message savedMessage = messageRepository.save(message);

        return MessageMapper.toDTO(savedMessage);
    }

    @Transactional(readOnly = true)
    public MessageDTO getMessageById(Long messageId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CONVERSATIONS);
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found with id: " + messageId));

        Long currentUserId = currentUserService.getCurrentUserId();

        if (message.getConversation() == null ||
                !message.getConversation().hasUser(currentUserId)) {
            throw new InvalidRequestException("You can only view messages from your own conversations.");
        }

        return MessageMapper.toDTO(message);
    }

    @Transactional(readOnly = true)
    public List<MessageDTO> getMessagesByConversationId(Long conversationId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CONVERSATIONS);
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Conversation not found with id: " + conversationId));

        Long currentUserId = currentUserService.getCurrentUserId();

        if (!conversation.hasUser(currentUserId)) {
            throw new InvalidRequestException("You can only view messages from your own conversations.");
        }

        return messageRepository.findByConversationConversationIdOrderByCreatedAtAsc(conversationId)
                .stream()
                .map(MessageMapper::toDTO)
                .collect(Collectors.toList());
    }

    public void deleteMessage(Long messageId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.SEND_MESSAGES);
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found with id: " + messageId));

        Long currentUserId = currentUserService.getCurrentUserId();

        if (message.getSender() == null ||
                !message.getSender().getUserId().equals(currentUserId)) {
            throw new InvalidRequestException("You can only delete your own messages.");
        }

        for (MessageAttachment attachment : message.getAttachments()) {
            fileStorageService.deleteFile(attachment.getStoredFileName());
        }

        messageRepository.delete(message);
    }

    public MessageDTO createMessageWithAttachments(
            Long conversationId,
            String content,
            List<MultipartFile> files
    ) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.SEND_MESSAGES);

        if (conversationId == null) {
            throw new InvalidRequestException("Conversation ID must not be null.");
        }

        User sender = currentUserService.getCurrentUser();

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Conversation not found with id: " + conversationId));

        if (!conversation.hasUser(sender.getUserId())) {
            throw new InvalidRequestException("You can only send messages in your own conversations.");
        }

        boolean hasContent = content != null && !content.trim().isEmpty();

        List<MultipartFile> validFiles = files == null
                ? List.of()
                : files.stream()
                .filter(file -> file != null && !file.isEmpty())
                .toList();

        boolean hasFiles = !validFiles.isEmpty();

        if (!hasContent && !hasFiles) {
            throw new InvalidRequestException("Message must contain text or at least one attachment.");
        }

        List<String> storedFileNames = new ArrayList<>();

        try {
            Message message = new Message();
            message.setConversation(conversation);
            message.setSender(sender);
            message.setContent(hasContent ? content.trim() : null);

            if (hasFiles) {
                message.setMessageType(determineMessageType(hasContent, validFiles));

                for (MultipartFile file : validFiles) {
                    validateAttachmentFile(file);

                    String storedFileName = fileStorageService.storeFile(file);
                    storedFileNames.add(storedFileName);

                    MessageAttachment attachment = new MessageAttachment();
                    attachment.setOriginalFileName(file.getOriginalFilename());
                    attachment.setStoredFileName(storedFileName);
                    attachment.setContentType(file.getContentType());
                    attachment.setFileSize(file.getSize());

                    message.addAttachment(attachment);
                }
            } else {
                message.setMessageType(MessageType.TEXT);
            }

            Message savedMessage = messageRepository.save(message);
            return MessageMapper.toDTO(savedMessage);

        } catch (RuntimeException ex) {
            for (String storedFileName : storedFileNames) {
                fileStorageService.deleteFile(storedFileName);
            }

            throw ex;
        }
    }

    private void validateAttachmentFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidRequestException("Uploaded file cannot be empty.");
        }

        long maxFileSize = 10 * 1024 * 1024; // 10 MB

        if (file.getSize() > maxFileSize) {
            throw new InvalidRequestException("File size cannot exceed 10 MB.");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.startsWith("image/")
                        || contentType.equals("application/pdf")
                        || contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))) {
            throw new InvalidRequestException("Unsupported file type.");
        }
    }

    private MessageType determineMessageType(boolean hasContent, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return MessageType.TEXT;
        }

        boolean hasImage = files.stream()
                .anyMatch(file -> file.getContentType() != null &&
                        file.getContentType().startsWith("image/"));

        boolean hasDocument = files.stream()
                .anyMatch(file -> file.getContentType() == null ||
                        !file.getContentType().startsWith("image/"));

        if (hasContent || (hasImage && hasDocument)) {
            return MessageType.MIXED;
        }

        return hasImage ? MessageType.IMAGE : MessageType.DOCUMENT;
    }
}
