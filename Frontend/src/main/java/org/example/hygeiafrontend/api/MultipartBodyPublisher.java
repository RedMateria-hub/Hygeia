package org.example.hygeiafrontend.api;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class MultipartBodyPublisher {

    private MultipartBodyPublisher() {
    }

    public record MultipartBody(HttpRequest.BodyPublisher bodyPublisher, String contentType) {
    }

    public static MultipartBody of(Map<String, String> formFields, List<Path> files)
            throws IOException {
        String boundary = "----HygeiaBoundary" + UUID.randomUUID();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        for (Map.Entry<String, String> entry : formFields.entrySet()) {
            String value = entry.getValue();
            if (value == null || value.isBlank()) {
                continue;
            }

            outputStream.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
            outputStream.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"\r\n\r\n")
                    .getBytes(StandardCharsets.UTF_8));
            outputStream.write(value.getBytes(StandardCharsets.UTF_8));
            outputStream.write("\r\n".getBytes(StandardCharsets.UTF_8));
        }

        if (files != null) {
            for (Path file : files) {
                if (file == null || !Files.exists(file) || Files.isDirectory(file)) {
                    continue;
                }

                String fileName = file.getFileName().toString();
                String contentType = detectContentType(file);

                outputStream.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
                outputStream.write(("Content-Disposition: form-data; name=\"files\"; filename=\"" + escapeFileName(fileName) + "\"\r\n")
                        .getBytes(StandardCharsets.UTF_8));
                outputStream.write(("Content-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                outputStream.write(Files.readAllBytes(file));
                outputStream.write("\r\n".getBytes(StandardCharsets.UTF_8));
            }
        }

        outputStream.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

        return new MultipartBody(
                HttpRequest.BodyPublishers.ofByteArray(outputStream.toByteArray()),
                "multipart/form-data; boundary=" + boundary
        );
    }

    private static String detectContentType(Path file) throws IOException {
        String fileName = file.getFileName().toString().toLowerCase();

        if (fileName.endsWith(".png")) {
            return "image/png";
        }
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (fileName.endsWith(".gif")) {
            return "image/gif";
        }
        if (fileName.endsWith(".pdf")) {
            return "application/pdf";
        }
        if (fileName.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        }

        String contentType = Files.probeContentType(file);
        return contentType == null ? "application/octet-stream" : contentType;
    }

    private static String escapeFileName(String fileName) {
        return fileName.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
