package org.example.hygeiafrontend.api.apiClients;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.example.hygeiafrontend.api.MultipartBodyPublisher;
import org.example.hygeiafrontend.models.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.List;

public class EmployeeDashboardApiClient {

    private static final String BASE_URL = "http://localhost:8080";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final Gson gson = new Gson();
    private final String authorizationHeader;

    public EmployeeDashboardApiClient(String authorizationHeader) {
        this.authorizationHeader = authorizationHeader;
    }

    public List<AgencySummary> getEmployeeAgencies(Long employeeId)
            throws IOException, InterruptedException {

        String body = get("/api/users/employees/" + employeeId + "/agencies");

        Type listType = new TypeToken<List<AgencySummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<ClientSummary> getEmployeeClients(Long employeeId)
            throws IOException, InterruptedException {

        String body = get("/api/users/employees/" + employeeId + "/clients");

        Type listType = new TypeToken<List<ClientSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<ShiftSummary> getEmployeeShifts(Long employeeId)
            throws IOException, InterruptedException {

        String body = get("/api/users/employees/" + employeeId + "/shifts");

        Type listType = new TypeToken<List<ShiftSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<AgencyAdminSummary> getAgencyAdminsForEmployee(Long employeeId)
            throws IOException, InterruptedException {

        String body = get("/api/users/employees/" + employeeId + "/agency-admins");

        Type listType = new TypeToken<List<AgencyAdminSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<ClientUserSummary> getClientUsersForEmployee(Long employeeId)
            throws IOException, InterruptedException {

        String body = get("/api/users/employees/" + employeeId + "/client-users");

        Type listType = new TypeToken<List<ClientUserSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }


    public List<ContractSummary> getEmployeeContracts()
            throws IOException, InterruptedException {

        String body = get("/api/contracts/employee/my-contracts");

        Type listType = new TypeToken<List<ContractSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<ConversationSummary> getConversationsForUser(Long userId)
            throws IOException, InterruptedException {

        String body = get("/api/conversations/get-user/" + userId);

        Type listType = new TypeToken<List<ConversationSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<MessageSummary> getMessages(Long conversationId)
            throws IOException, InterruptedException {

        String body = get("/api/conversations/get-messages/" + conversationId);

        Type listType = new TypeToken<List<MessageSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public ConversationSummary getConversationBetweenUsers(Long user1Id, Long user2Id)
            throws IOException, InterruptedException {

        String body = get("/api/conversations/between?user1Id=" + user1Id + "&user2Id=" + user2Id);
        return gson.fromJson(body, ConversationSummary.class);
    }

    public ConversationSummary createConversation(Long user1Id, Long user2Id)
            throws IOException, InterruptedException {

        String json = """
                {
                    "user1Id": %d,
                    "user2Id": %d
                }
                """.formatted(user1Id, user2Id);

        String body = post("/api/conversations/create-conversation", json);
        return gson.fromJson(body, ConversationSummary.class);
    }

    public void sendMessage(Long conversationId, Long senderId, String content)
            throws IOException, InterruptedException {

        String json = """
                {
                    "conversationId": %d,
                    "senderId": %d,
                    "content": "%s"
                }
                """.formatted(
                conversationId,
                senderId,
                escapeJson(content)
        );

        post("/api/conversations/send-message", json);
    }

    public void sendMessageWithAttachments(Long conversationId, String content, List<Path> files)
            throws IOException, InterruptedException {

        MultipartBodyPublisher.MultipartBody multipartBody = MultipartBodyPublisher.of(
                Map.of("content", content == null ? "" : content),
                files
        );

        HttpRequest request = requestBuilder("/api/conversations/send-message/with-attachments/" + conversationId)
                .header("Content-Type", multipartBody.contentType())
                .POST(multipartBody.bodyPublisher())
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException(
                    "Request failed: " + response.statusCode() + "\n" + response.body()
            );
        }
    }

    public byte[] downloadAttachment(Long attachmentId)
            throws IOException, InterruptedException {

        HttpRequest request = requestBuilder("/api/conversations/attachments/" + attachmentId + "/download")
                .GET()
                .build();

        HttpResponse<byte[]> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofByteArray()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Download failed: " + response.statusCode());
        }

        return response.body();
    }

    public Path downloadAttachmentToFile(Long attachmentId, String originalFileName)
            throws IOException, InterruptedException {

        byte[] bytes = downloadAttachment(attachmentId);
        Path downloadsDirectory = Path.of(System.getProperty("user.home"), "Downloads", "HygeiaAttachments");
        Files.createDirectories(downloadsDirectory);

        String safeFileName = originalFileName == null || originalFileName.isBlank()
                ? "attachment-" + attachmentId
                : originalFileName.replaceAll("[\\/:*?\"<>|]", "_");

        Path outputPath = downloadsDirectory.resolve(safeFileName);
        Files.write(outputPath, bytes);
        return outputPath;
    }

    private HttpRequest.Builder requestBuilder(String endpoint) {
        return HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Authorization", authorizationHeader);
    }

    private String get(String endpoint) throws IOException, InterruptedException {
        HttpRequest request = requestBuilder(endpoint)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException(
                    "Request failed: " + response.statusCode() + "\n" + response.body()
            );
        }

        return response.body();
    }

    private String post(String endpoint, String json)
            throws IOException, InterruptedException {

        HttpRequest request = requestBuilder(endpoint)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException(
                    "Request failed: " + response.statusCode() + "\n" + response.body()
            );
        }

        return response.body();
    }

    private String delete(String endpoint) throws IOException, InterruptedException {
        HttpRequest request = requestBuilder(endpoint)
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException(
                    "Request failed: " + response.statusCode() + "\n" + response.body()
            );
        }

        return response.body();
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
    public void uploadMyProfilePicture(Path file)
            throws IOException, InterruptedException {

        MultipartBodyPublisher.MultipartBody multipartBody = MultipartBodyPublisher.of(
                Map.of(),
                List.of(file)
        );

        HttpRequest request = requestBuilder("/api/users/profile-picture/me")
                .header("Content-Type", multipartBody.contentType())
                .POST(multipartBody.bodyPublisher())
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Profile picture upload failed: " + response.body());
        }
    }

    public void removeMyProfilePicture()
            throws IOException, InterruptedException {
        delete("/api/users/profile-picture/me");
    }

}