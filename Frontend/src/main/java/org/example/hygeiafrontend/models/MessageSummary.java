package org.example.hygeiafrontend.models;

import java.util.ArrayList;
import java.util.List;

public class MessageSummary {

    private Long messageId;
    private Long conversationId;
    private Long senderId;
    private String senderName;
    private String content;
    private String messageType;
    private List<MessageAttachmentSummary> attachments = new ArrayList<>();
    private String createdAt;

    public Long getMessageId() {
        return messageId;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getContent() {
        return content;
    }

    public String getMessageType() {
        return messageType;
    }

    public List<MessageAttachmentSummary> getAttachments() {
        return attachments == null ? List.of() : attachments;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        String safeContent = content == null ? "" : content;
        int fileCount = getAttachments().size();
        String attachmentText = fileCount == 0 ? "" : " (" + fileCount + " attachment" + (fileCount == 1 ? "" : "s") + ")";
        return senderName + ": " + safeContent + attachmentText;
    }
}
