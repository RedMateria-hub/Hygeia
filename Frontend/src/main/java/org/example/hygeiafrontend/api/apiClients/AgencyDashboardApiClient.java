package org.example.hygeiafrontend.api.apiClients;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.example.hygeiafrontend.api.MultipartBodyPublisher;
import org.example.hygeiafrontend.api.requests.ContractCreateRequest;
import org.example.hygeiafrontend.api.requests.AgencyAdminCreateRequest;
import org.example.hygeiafrontend.models.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class AgencyDashboardApiClient {

    private static final String BASE_URL = "http://localhost:8080";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final Gson gson = new Gson();
    private final String authorizationHeader;

    public AgencyDashboardApiClient(String authorizationHeader) {
        this.authorizationHeader = authorizationHeader;
    }

    public List<EmployeeSummary> getAgencyEmployees(Long agencyId)
            throws IOException, InterruptedException {

        String body = get("/api/agencies/" + agencyId + "/employees");

        Type listType = new TypeToken<List<EmployeeSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<ClientSummary> getAgencyClients(Long agencyId)
            throws IOException, InterruptedException {

        String body = get("/api/agencies/" + agencyId + "/clients");

        Type listType = new TypeToken<List<ClientSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<ClientUserSummary> getClientUsers(Long clientId)
            throws IOException, InterruptedException {

        String body = get("/api/users/client-users/get-by-client/" + clientId);

        Type listType = new TypeToken<List<ClientUserSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<ConversationSummary> getConversationsForUser(Long userId)
            throws IOException, InterruptedException {

        String body = get("/api/conversations/get-user/" + userId);

        Type listType = new TypeToken<List<ConversationSummary>>() {}.getType();
        return gson.fromJson(body, listType);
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
            throw new RuntimeException("Request failed: " + response.statusCode() + "\n" + response.body());
        }

        return response.body();
    }

    private String post(String endpoint, String json) throws IOException, InterruptedException {
        HttpRequest request = requestBuilder(endpoint)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Request failed: " + response.statusCode() + "\n" + response.body());
        }

        return response.body();
    }

    private String put(String endpoint, String json)
            throws IOException, InterruptedException {

        HttpRequest request = requestBuilder(endpoint)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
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

    private String patch(String endpoint, String json)
            throws IOException, InterruptedException {

        HttpRequest request = requestBuilder(endpoint)
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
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

    public List<MessageSummary> getMessages(Long conversationId)
            throws IOException, InterruptedException {

        String body = get("/api/conversations/get-messages/" + conversationId);

        Type listType = new TypeToken<List<MessageSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<EmployeeSummary> searchEmployees(String query)
            throws IOException, InterruptedException {

        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String body = get("/api/agencies/search-employees?query=" + encodedQuery);

        Type listType = new TypeToken<List<EmployeeSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<ClientSummary> searchClients(String query)
            throws IOException, InterruptedException {

        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String body = get("/api/agencies/search-clients?query=" + encodedQuery);

        Type listType = new TypeToken<List<ClientSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public void addEmployeeToAgency(Long agencyId, Long employeeId)
            throws IOException, InterruptedException {

        put("/api/agencies/" + agencyId + "/add-employee/" + employeeId, "{}");
    }

    public void addClientToAgency(Long agencyId, Long clientId)
            throws IOException, InterruptedException {

        put("/api/agencies/" + agencyId + "/add-client/" + clientId, "{}");
    }

    public void removeEmployeeFromAgency(Long agencyId, Long employeeId)
            throws IOException, InterruptedException {

        delete("/api/agencies/" + agencyId + "/remove-employee/" + employeeId);
    }

    public void removeClientFromAgency(Long agencyId, Long clientId)
            throws IOException, InterruptedException {

        delete("/api/agencies/" + agencyId + "/remove-client/" + clientId);
    }

    public List<ShiftSummary> getClientShifts(Long clientId)
            throws IOException, InterruptedException {

        String body = get("/api/clients/" + clientId + "/shifts");

        Type listType = new TypeToken<List<ShiftSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<ShiftSummary> getAllShifts()
            throws IOException, InterruptedException {

        String body = get("/api/shifts/regular-shifts/get-all-shifts");

        Type listType = new TypeToken<List<ShiftSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }


    public List<ContractSummary> getContracts()
            throws IOException, InterruptedException {

        String body = get("/api/contracts/get-all-contracts");

        Type listType = new TypeToken<List<ContractSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public ContractSummary createContract(ContractCreateRequest request)
            throws IOException, InterruptedException {

        String endDateJson = request.getEndDate() == null || request.getEndDate().isBlank()
                ? "null"
                : "\"" + escapeJson(request.getEndDate()) + "\"";

        String json = """
                {
                    "agencyId": %d,
                    "clientId": %d,
                    "employeeId": %d,
                    "agencyPercentage": %s,
                    "startDate": "%s",
                    "endDate": %s
                }
                """.formatted(
                request.getAgencyId(),
                request.getClientId(),
                request.getEmployeeId(),
                request.getAgencyPercentage().toPlainString(),
                escapeJson(request.getStartDate()),
                endDateJson
        );

        String body = post("/api/contracts/create-contract", json);
        return gson.fromJson(body, ContractSummary.class);
    }

    public List<RoleSummary> getRoles()
            throws IOException, InterruptedException {

        String body = get("/api/roles/get-all-roles");

        Type listType = new TypeToken<List<RoleSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public RoleSummary createRole(String name, Long agencyId, List<String> permissions)
            throws IOException, InterruptedException {

        String json = """
                {
                    "name": "%s",
                    "agencyId": %d,
                    "permissions": [%s]
                }
                """.formatted(
                escapeJson(name),
                agencyId,
                toJsonStringArray(permissions)
        );

        String body = post("/api/roles/create-role", json);
        return gson.fromJson(body, RoleSummary.class);
    }

    public RoleSummary updateRole(Long roleId, String name, Long agencyId, List<String> permissions)
            throws IOException, InterruptedException {

        String json = """
                {
                    "name": "%s",
                    "agencyId": %d,
                    "permissions": [%s]
                }
                """.formatted(
                escapeJson(name),
                agencyId,
                toJsonStringArray(permissions)
        );

        String body = put("/api/roles/update-role/" + roleId, json);
        return gson.fromJson(body, RoleSummary.class);
    }

    public void deleteRole(Long roleId)
            throws IOException, InterruptedException {

        delete("/api/roles/delete-role/" + roleId);
    }

    public List<AgencyAdminSummary> getAgencyAdmins()
            throws IOException, InterruptedException {

        String body = get("/api/users/agency-admins/get-all-agency-admins");

        Type listType = new TypeToken<List<AgencyAdminSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public List<AgencyAdminSummary> getAgencyAdminConversationRecipients()
            throws IOException, InterruptedException {

        String body = get("/api/users/agency-admins/my-agency-conversation-recipients");

        Type listType = new TypeToken<List<AgencyAdminSummary>>() {}.getType();
        return gson.fromJson(body, listType);
    }

    public AgencyAdminSummary createAgencyAdmin(AgencyAdminCreateRequest request)
            throws IOException, InterruptedException {

        String json = """
                {
                    "firstName": "%s",
                    "lastName": "%s",
                    "password": "%s",
                    "email": "%s",
                    "phoneNumber": "%s",
                    "birthDate": "%s",
                    "gender": "%s",
                    "agencyId": %d,
                    "roleId": %d
                }
                """.formatted(
                escapeJson(request.getFirstName()),
                escapeJson(request.getLastName()),
                escapeJson(request.getPassword()),
                escapeJson(request.getEmail()),
                escapeJson(request.getPhoneNumber()),
                request.getBirthDate(),
                escapeJson(request.getGender()),
                request.getAgencyId(),
                request.getRoleId()
        );

        String body = post("/api/users/agency-admins/create-agency-admin", json);
        return gson.fromJson(body, AgencyAdminSummary.class);
    }

    public AgencyAdminSummary updateAgencyAdminRole(AgencyAdminSummary admin, Long roleId)
            throws IOException, InterruptedException {

        String birthDateJson = admin.getBirthDate() == null || admin.getBirthDate().isBlank()
                ? "null"
                : "\"" + escapeJson(admin.getBirthDate()) + "\"";
        String genderJson = admin.getGender() == null || admin.getGender().isBlank()
                ? "null"
                : "\"" + escapeJson(admin.getGender()) + "\"";

        String json = """
                {
                    "userId": %d,
                    "firstName": "%s",
                    "lastName": "%s",
                    "email": "%s",
                    "phoneNumber": "%s",
                    "birthDate": %s,
                    "gender": %s,
                    "active": %s,
                    "agencyId": %d,
                    "roleId": %d
                }
                """.formatted(
                admin.getUserId(),
                escapeJson(admin.getFirstName()),
                escapeJson(admin.getLastName()),
                escapeJson(admin.getEmail()),
                escapeJson(admin.getPhoneNumber()),
                birthDateJson,
                genderJson,
                admin.isActive(),
                admin.getAgencyId(),
                roleId
        );

        String body = put("/api/users/agency-admins/update-agency-admin/" + admin.getUserId(), json);
        return gson.fromJson(body, AgencyAdminSummary.class);
    }

    public void deleteAgencyAdmin(Long adminId)
            throws IOException, InterruptedException {

        delete("/api/users/agency-admins/delete-agency-admin/" + adminId);
    }

    private String toJsonStringArray(List<String> values) {
        StringBuilder builder = new StringBuilder();

        for (int index = 0; index < values.size(); index++) {
            if (index > 0) {
                builder.append(", ");
            }
            builder.append("\"").append(escapeJson(values.get(index))).append("\"");
        }

        return builder.toString();
    }

    public ShiftSummary assignEmployeeToShift(Long shiftId, Long employeeId)
            throws IOException, InterruptedException {

        String body = patch(
                "/api/shifts/regular-shifts/" + shiftId + "/assign-employee/" + employeeId,
                "{}"
        );

        return gson.fromJson(body, ShiftSummary.class);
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