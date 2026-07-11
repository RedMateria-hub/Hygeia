package org.example.conversations.dtos;

public class MessageAttachmentDTO {
    private Long attachmentId;
    private String originalFileName;
    private String fileUrl;
    private String contentType;
    private Long fileSize;

    public MessageAttachmentDTO() {
    }

    public MessageAttachmentDTO(Long attachmentId, String originalFileName, String fileUrl, String contentType, Long fileSize) {
        this.attachmentId = attachmentId;
        this.originalFileName = originalFileName;
        this.fileUrl = fileUrl;
        this.contentType = contentType;
        this.fileSize = fileSize;
    }

    public Long getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(Long attachmentId) {
        this.attachmentId = attachmentId;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
}