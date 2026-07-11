package org.example.conversations.services;

import org.example.conversations.dtos.ConversationCreateDTO;
import org.example.conversations.dtos.ConversationDTO;
import org.example.conversations.entities.Conversation;
import org.example.conversations.mappers.ConversationMapper;
import org.example.conversations.repositories.ConversationRepository;
import org.example.roles.enums.Permission;
import org.example.roles.services.PermissionService;
import org.example.exceptions.DuplicateResourceException;
import org.example.exceptions.InvalidRequestException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.users.entities.AgencyAdmin;
import org.example.users.entities.User;
import org.example.users.repositories.UserRepository;
import org.example.users.services.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final PermissionService permissionService;


    public ConversationService(ConversationRepository conversationRepository,
                               UserRepository userRepository,
                               CurrentUserService currentUserService,
                               PermissionService permissionService) {
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.permissionService = permissionService;
    }

    @Transactional
    public ConversationDTO createConversation(ConversationCreateDTO dto) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CONVERSATIONS);
        Long currentUserId = currentUserService.getCurrentUserId();

        if (!currentUserId.equals(dto.getUser1Id()) && !currentUserId.equals(dto.getUser2Id())) {
            throw new InvalidRequestException("You must be one of the users in the conversation.");
        }

        if (dto.getUser1Id().equals(dto.getUser2Id())) {
            throw new InvalidRequestException("A conversation must have two different users.");
        }

        User user1 = userRepository.findById(dto.getUser1Id())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + dto.getUser1Id()));

        User user2 = userRepository.findById(dto.getUser2Id())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + dto.getUser2Id()));

        validateAgencyAdminConversationAccess(user1, user2);

        Conversation existingConversation =
                conversationRepository.findByUsers(dto.getUser1Id(), dto.getUser2Id()).orElse(null);

        if (existingConversation != null) {
            throw new DuplicateResourceException("A conversation between these users already exists.");
        }

        Conversation conversation = ConversationMapper.toEntity(dto, user1, user2);
        Conversation savedConversation = conversationRepository.save(conversation);

        return ConversationMapper.toDTO(savedConversation);
    }

    @Transactional(readOnly = true)
    public ConversationDTO getConversationById(Long conversationId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CONVERSATIONS);
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Conversation not found with id: " + conversationId));

        ensureCurrentUserIsInConversation(conversation);

        return ConversationMapper.toDTO(conversation);
    }

    @Transactional(readOnly = true)
    public List<ConversationDTO> getMyConversations() {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CONVERSATIONS);
        Long currentUserId = currentUserService.getCurrentUserId();

        return conversationRepository.findByUser1UserIdOrUser2UserId(currentUserId, currentUserId)
                .stream()
                .map(ConversationMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ConversationDTO> getConversationsByUserId(Long userId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CONVERSATIONS);
        Long currentUserId = currentUserService.getCurrentUserId();

        if (!currentUserId.equals(userId)) {
            throw new InvalidRequestException("You can only view your own conversations.");
        }

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        return conversationRepository.findByUser1UserIdOrUser2UserId(userId, userId)
                .stream()
                .map(ConversationMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ConversationDTO getConversationBetweenUsers(Long user1Id, Long user2Id) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CONVERSATIONS);
        if (user1Id == null || user2Id == null) {
            throw new InvalidRequestException("Both user IDs are required.");
        }

        Long currentUserId = currentUserService.getCurrentUserId();

        if (!currentUserId.equals(user1Id) && !currentUserId.equals(user2Id)) {
            throw new InvalidRequestException("You can only access conversations you are part of.");
        }

        Conversation conversation = conversationRepository.findByUsers(user1Id, user2Id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Conversation not found between users " + user1Id + " and " + user2Id));

        ensureCurrentUserIsInConversation(conversation);

        return ConversationMapper.toDTO(conversation);
    }

    @Transactional
    public void deleteConversation(Long conversationId) {
        permissionService.requireIfCurrentUserIsAgencyAdmin(Permission.VIEW_CONVERSATIONS);
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Conversation not found with id: " + conversationId));

        ensureCurrentUserIsInConversation(conversation);

        conversationRepository.delete(conversation);
    }


    private void validateAgencyAdminConversationAccess(User user1, User user2) {
        if (user1 instanceof AgencyAdmin admin1 && user2 instanceof AgencyAdmin admin2) {
            if (admin1.getAgency() == null || admin2.getAgency() == null ||
                    admin1.getAgency().getAgencyId() == null || admin2.getAgency().getAgencyId() == null ||
                    !admin1.getAgency().getAgencyId().equals(admin2.getAgency().getAgencyId())) {
                throw new InvalidRequestException("Agency admins can only message agency admins from the same agency.");
            }
        }
    }

    private void ensureCurrentUserIsInConversation(Conversation conversation) {
        Long currentUserId = currentUserService.getCurrentUserId();

        if (!conversation.hasUser(currentUserId)) {
            throw new InvalidRequestException("You can only access your own conversations.");
        }
    }
}