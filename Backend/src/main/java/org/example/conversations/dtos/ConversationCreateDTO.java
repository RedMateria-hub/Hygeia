package org.example.conversations.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ConversationCreateDTO {
    @NotNull(message = "User 1 ID is required")
    @Positive(message = "User 1 ID must be positive")
    private Long user1Id;
    @NotNull(message = "User 2 ID is required")
    @Positive(message = "User 2 ID must be positive")
    private Long user2Id;

    public ConversationCreateDTO(){
    }

    public ConversationCreateDTO(Long user1Id, Long user2Id) {
        this.user1Id = user1Id;
        this.user2Id = user2Id;
    }

    public Long getUser1Id() {
        return user1Id;
    }

    public void setUser1Id(Long user1Id) {
        this.user1Id = user1Id;
    }

    public Long getUser2Id() {
        return user2Id;
    }

    public void setUser2Id(Long user2Id) {
        this.user2Id = user2Id;
    }
}
