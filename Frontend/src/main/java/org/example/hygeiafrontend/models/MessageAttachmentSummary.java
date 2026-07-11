package org.example.hygeiafrontend.models;

public class MessageAttachmentSummary {

    private Long attachmentId;
    private String originalFileName;
    private String fileUrl;
    private String contentType;
    private Long fileSize;

    public Long getAttachmentId() {
        return attachmentId;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public String getContentType() {
        return contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public boolean isImage() {
        return contentType != null && contentType.toLowerCase().startsWith("image/");
    }
}
