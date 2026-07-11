package org.example.hygeiafrontend.models;

public class ConversationSummary {

    private Long conversationId;
    private Long user1Id;
    private String user1Name;
    private Long user2Id;
    private String user2Name;

    public Long getConversationId() {
        return conversationId;
    }

    public Long getUser1Id() {
        return user1Id;
    }

    public Long getUser2Id() {
        return user2Id;
    }

    public String getOtherUserName(Long currentUserId) {
        if (currentUserId.equals(user1Id)) {
            return user2Name;
        }

        return user1Name;
    }

    @Override
    public String toString() {
        return user1Name + " / " + user2Name;
    }
}