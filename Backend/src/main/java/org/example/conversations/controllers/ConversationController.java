package org.example.conversations.controllers;

import jakarta.validation.Valid;
import org.example.conversations.dtos.ConversationCreateDTO;
import org.example.conversations.dtos.ConversationDTO;
import org.example.conversations.dtos.MessageCreateDTO;
import org.example.conversations.dtos.MessageDTO;
import org.example.conversations.entities.MessageAttachment;
import org.example.conversations.services.ConversationService;
import org.example.conversations.services.MessageAttachmentService;
import org.example.conversations.services.MessageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;
    private final MessageService messageService;
    private final MessageAttachmentService messageAttachmentService;

    public ConversationController(ConversationService conversationService,
                                  MessageService messageService,
                                  MessageAttachmentService messageAttachmentService) {
        this.conversationService = conversationService;
        this.messageService = messageService;
        this.messageAttachmentService = messageAttachmentService;
    }

    @PostMapping("/create-conversation")
    public ResponseEntity<ConversationDTO> createConversation(@Valid @RequestBody ConversationCreateDTO dto) {
        ConversationDTO createdConversation = conversationService.createConversation(dto);
        return new ResponseEntity<>(createdConversation, HttpStatus.CREATED);
    }

    @GetMapping("/get-conversation/{conversationId}")
    public ResponseEntity<ConversationDTO> getConversationById(@PathVariable Long conversationId) {
        ConversationDTO conversation = conversationService.getConversationById(conversationId);
        return ResponseEntity.ok(conversation);
    }

    @GetMapping("/get-all-conversations")
    public ResponseEntity<List<ConversationDTO>> getAllConversations() {
        List<ConversationDTO> conversations = conversationService.getMyConversations();
        return ResponseEntity.ok(conversations);
    }

    @GetMapping("/get-user/{userId}")
    public ResponseEntity<List<ConversationDTO>> getConversationsByUserId(@PathVariable Long userId) {
        List<ConversationDTO> conversations = conversationService.getConversationsByUserId(userId);
        return ResponseEntity.ok(conversations);
    }

    @GetMapping("/between")
    public ResponseEntity<ConversationDTO> getConversationBetweenUsers(@RequestParam Long user1Id,
                                                                       @RequestParam Long user2Id) {
        ConversationDTO conversation = conversationService.getConversationBetweenUsers(user1Id, user2Id);
        return ResponseEntity.ok(conversation);
    }

    @DeleteMapping("/delete-conversation/{conversationId}")
    public ResponseEntity<Void> deleteConversation(@PathVariable Long conversationId) {
        conversationService.deleteConversation(conversationId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/get-messages/{conversationId}")
    public ResponseEntity<List<MessageDTO>> getMessagesByConversationId(@PathVariable Long conversationId) {
        List<MessageDTO> messages = messageService.getMessagesByConversationId(conversationId);
        return ResponseEntity.ok(messages);
    }

    @PostMapping("/send-message")
    public ResponseEntity<MessageDTO> createMessage(@Valid @RequestBody MessageCreateDTO dto) {
        MessageDTO createdMessage = messageService.createMessage(dto);
        return new ResponseEntity<>(createdMessage, HttpStatus.CREATED);
    }

    @PostMapping(
            value = "/send-message/with-attachments/{conversationId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<MessageDTO> createMessageWithAttachments(
            @PathVariable Long conversationId,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) List<MultipartFile> files
    ) {
        MessageDTO message = messageService.createMessageWithAttachments(
                conversationId,
                content,
                files
        );

        return new ResponseEntity<>(message, HttpStatus.CREATED);
    }

    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<byte[]> downloadAttachment(@PathVariable Long attachmentId) {
        MessageAttachment attachment = messageAttachmentService.getAttachmentEntity(attachmentId);
        byte[] fileBytes = messageAttachmentService.downloadAttachment(attachmentId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + attachment.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(attachment.getContentType()))
                .body(fileBytes);
    }
}
