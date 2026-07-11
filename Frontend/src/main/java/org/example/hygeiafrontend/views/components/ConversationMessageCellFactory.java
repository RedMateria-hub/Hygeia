package org.example.hygeiafrontend.views.components;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.example.hygeiafrontend.models.MessageAttachmentSummary;
import org.example.hygeiafrontend.models.MessageSummary;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class ConversationMessageCellFactory {

    private ConversationMessageCellFactory() {
    }

    public static ListCell<MessageSummary> create(
            Long currentUserId,
            Function<Long, byte[]> imageDownloader,
            BiFunction<Long, String, Path> fileDownloader,
            Label statusLabel
    ) {
        return new ListCell<>() {
            @Override
            protected void updateItem(MessageSummary message, boolean empty) {
                super.updateItem(message, empty);

                if (empty || message == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                boolean mine = message.getSenderId() != null && message.getSenderId().equals(currentUserId);

                VBox bubble = new VBox(8);
                bubble.setMaxWidth(520);
                bubble.setPadding(new Insets(10, 14, 10, 14));
                bubble.getStyleClass().add(mine ? "message-bubble-mine" : "message-bubble-other");

                Label sender = new Label(mine ? "You" : safe(message.getSenderName()));
                sender.getStyleClass().add("message-sender");

                bubble.getChildren().add(sender);

                if (message.getContent() != null && !message.getContent().isBlank()) {
                    Label content = new Label(message.getContent());
                    content.setWrapText(true);
                    content.getStyleClass().add("message-text");
                    bubble.getChildren().add(content);
                }

                for (MessageAttachmentSummary attachment : message.getAttachments()) {
                    if (attachment.isImage()) {
                        bubble.getChildren().add(createImagePreview(attachment, imageDownloader, statusLabel));
                    } else {
                        bubble.getChildren().add(createFileButton(attachment, imageDownloader, statusLabel));
                    }
                }

                HBox row = new HBox(bubble);
                row.setPadding(new Insets(6, 8, 6, 8));
                row.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
                row.getStyleClass().add("message-row");

                setText(null);
                setGraphic(row);
            }
        };
    }

    private static VBox createImagePreview(
            MessageAttachmentSummary attachment,
            Function<Long, byte[]> imageDownloader,
            Label statusLabel
    ) {
        VBox imageBox = new VBox(6);
        imageBox.getStyleClass().add("attachment-box");

        Label imageName = new Label("Image: " + safe(attachment.getOriginalFileName()));
        imageName.getStyleClass().add("attachment-name");

        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(36, 36);

        Button saveImageButton = createSaveAttachmentButton(
                "Save image as..." + formatSize(attachment.getFileSize()),
                attachment,
                imageDownloader,
                statusLabel
        );

        imageBox.getChildren().addAll(imageName, loading, saveImageButton);

        Thread thread = new Thread(() -> {
            try {
                byte[] bytes = imageDownloader.apply(attachment.getAttachmentId());
                Image image = new Image(new ByteArrayInputStream(bytes), 260, 180, true, true);
                ImageView imageView = new ImageView(image);
                imageView.setPreserveRatio(true);
                imageView.setFitWidth(260);
                imageView.setFitHeight(180);

                Platform.runLater(() -> imageBox.getChildren().set(1, imageView));
            } catch (Exception exception) {
                Platform.runLater(() -> {
                    imageBox.getChildren().set(1, new Label("Could not load image preview."));
                    statusLabel.setText(exception.getMessage());
                });
            }
        });
        thread.setDaemon(true);
        thread.start();

        return imageBox;
    }

    private static Button createFileButton(
            MessageAttachmentSummary attachment,
            Function<Long, byte[]> attachmentDownloader,
            Label statusLabel
    ) {
        return createSaveAttachmentButton(
                "Save attachment as... " + safe(attachment.getOriginalFileName()) + formatSize(attachment.getFileSize()),
                attachment,
                attachmentDownloader,
                statusLabel
        );
    }

    private static Button createSaveAttachmentButton(
            String buttonText,
            MessageAttachmentSummary attachment,
            Function<Long, byte[]> attachmentDownloader,
            Label statusLabel
    ) {
        Button fileButton = new Button(buttonText);
        fileButton.getStyleClass().add("attachment-button");
        fileButton.setMaxWidth(Double.MAX_VALUE);
        fileButton.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Choose where to save attachment");
            fileChooser.setInitialFileName(defaultFileName(attachment));
            addExtensionFilters(fileChooser, attachment);

            Window owner = fileButton.getScene() == null ? null : fileButton.getScene().getWindow();
            File selectedFile = fileChooser.showSaveDialog(owner);

            if (selectedFile == null) {
                statusLabel.setText("Attachment save cancelled.");
                return;
            }

            Path selectedPath = ensureExpectedExtension(selectedFile.toPath(), attachment);
            statusLabel.setText("Saving attachment...");
            Thread thread = new Thread(() -> {
                try {
                    byte[] bytes = attachmentDownloader.apply(attachment.getAttachmentId());
                    if (bytes == null || bytes.length == 0) {
                        throw new IOException("The downloaded attachment is empty. Please upload the file again or check the backend attachment endpoint.");
                    }

                    Files.write(
                            selectedPath,
                            bytes,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.TRUNCATE_EXISTING,
                            StandardOpenOption.WRITE
                    );

                    Platform.runLater(() -> statusLabel.setText("Saved attachment to: " + selectedPath));
                } catch (Exception exception) {
                    Platform.runLater(() -> statusLabel.setText("Could not save attachment: " + exception.getMessage()));
                }
            });
            thread.setDaemon(true);
            thread.start();
        });
        return fileButton;
    }

    private static void addExtensionFilters(FileChooser fileChooser, MessageAttachmentSummary attachment) {
        String extension = getExtension(defaultFileName(attachment));
        String contentType = safe(attachment.getContentType()).toLowerCase(Locale.ROOT);

        if (!extension.isBlank()) {
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter(extension.toUpperCase(Locale.ROOT) + " file", "*" + extension)
            );
        } else if (contentType.equals("image/png")) {
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG image", "*.png"));
        } else if (contentType.equals("image/jpeg")) {
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JPEG image", "*.jpg", "*.jpeg"));
        } else if (contentType.equals("application/pdf")) {
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF document", "*.pdf"));
        }

        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("All files", "*.*"));
    }

    private static Path ensureExpectedExtension(Path selectedPath, MessageAttachmentSummary attachment) {
        String selectedName = selectedPath.getFileName() == null ? "" : selectedPath.getFileName().toString();
        if (getExtension(selectedName).isBlank()) {
            String expectedExtension = getExtension(defaultFileName(attachment));
            if (!expectedExtension.isBlank()) {
                return selectedPath.resolveSibling(selectedName + expectedExtension);
            }
        }

        return selectedPath;
    }

    private static String getExtension(String fileName) {
        String safeName = safe(fileName);
        int lastDot = safeName.lastIndexOf('.');
        if (lastDot < 0 || lastDot == safeName.length() - 1) {
            return "";
        }

        String extension = safeName.substring(lastDot).toLowerCase(Locale.ROOT);
        return extension.matches("\\.[a-z0-9]{1,10}") ? extension : "";
    }

    private static String defaultFileName(MessageAttachmentSummary attachment) {
        String originalName = safe(attachment.getOriginalFileName()).trim();
        if (originalName.isEmpty()) {
            return "attachment-" + attachment.getAttachmentId();
        }

        return originalName.replaceAll("[\\/:*?\"<>|]", "_");
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String formatSize(Long bytes) {
        if (bytes == null || bytes <= 0) {
            return "";
        }

        if (bytes < 1024) {
            return " (" + bytes + " B)";
        }

        if (bytes < 1024 * 1024) {
            return " (" + (bytes / 1024) + " KB)";
        }

        return " (" + String.format("%.1f", bytes / 1024.0 / 1024.0) + " MB)";
    }
}
