package org.example.conversations.dtos;

import java.time.LocalDateTime;

public class ConversationDTO {
    private Long conversationId;

    private Long user1Id;
    private String user1Name;

    private Long user2Id;
    private String user2Name;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public ConversationDTO() {
    }

    public ConversationDTO(Long conversationId, Long user1Id, String user1Name,
                           Long user2Id, String user2Name,
                           LocalDateTime createdAt, LocalDateTime modifiedAt) {
        this.conversationId = conversationId;
        this.user1Id = user1Id;
        this.user1Name = user1Name;
        this.user2Id = user2Id;
        this.user2Name = user2Name;
        this.createdAt = createdAt;
        this.modifiedAt = modifiedAt;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public Long getUser1Id() {
        return user1Id;
    }

    public void setUser1Id(Long user1Id) {
        this.user1Id = user1Id;
    }

    public String getUser1Name() {
        return user1Name;
    }

    public void setUser1Name(String user1Name) {
        this.user1Name = user1Name;
    }

    public Long getUser2Id() {
        return user2Id;
    }

    public void setUser2Id(Long user2Id) {
        this.user2Id = user2Id;
    }

    public String getUser2Name() {
        return user2Name;
    }

    public void setUser2Name(String user2Name) {
        this.user2Name = user2Name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt;
    }

    public void setModifiedAt(LocalDateTime modifiedAt) {
        this.modifiedAt = modifiedAt;
    }
}
