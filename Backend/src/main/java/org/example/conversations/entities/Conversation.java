package org.example.conversations.entities;

import jakarta.persistence.*;
import org.example.users.entities.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "conversations")
public class Conversation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="conversation_id", nullable = false)
    private Long conversationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_1_id", referencedColumnName = "user_id", nullable = false)
    private User user1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_2_id", referencedColumnName = "user_id", nullable = false)
    private User user2;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Message> messages = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "modified_at")
    private LocalDateTime modifiedAt;


    public Conversation(){

    }

    public Conversation(User user1, User user2) {
        this.user1 = user1;
        this.user2 = user2;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public User getUser2() {
        return user2;
    }

    public void setUser2(User user2) {
        this.user2 = user2;
    }

    public User getUser1() {
        return user1;
    }

    public void setUser1(User user1) {
        this.user1 = user1;
    }

    public boolean hasUser(Long userId) {
        if (userId == null) {
            return false;
        }

        return Objects.equals(user1 != null ? user1.getUserId() : null, userId)
                || Objects.equals(user2 != null ? user2.getUserId() : null, userId);
    }

    public User getOtherUser(User user) {
        if (user == null) {
            return null;
        }
        if (user.equals(user1)) {
            return user2;
        }
        if (user.equals(user2)) {
            return user1;
        }
        return null;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void addMessage(Message message) {
        if (message != null) {
            messages.add(message);
            message.setConversation(this);
        }
    }

    public void removeMessage(Message message) {
        if (message != null) {
            messages.remove(message);
            message.setConversation(null);
        }
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        modifiedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        modifiedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Conversation)) return false;
        Conversation conversation = (Conversation) o;
        return conversationId != null && conversationId.equals(conversation.conversationId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
