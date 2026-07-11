package org.example.hygeiafrontend.api.apiClients;

import org.example.hygeiafrontend.api.requests.IndividualClientRegistrationRequest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IndividualClientRegistrationApiClient {

    private static final String BASE_URL = "http://localhost:8080";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public void registerIndividualClientWithSuperAdmin(IndividualClientRegistrationRequest request)
            throws IOException, InterruptedException {

        Long clientId = createIndividualClient(request);
        createClientSuperAdmin(request, clientId);
    }

    private Long createIndividualClient(IndividualClientRegistrationRequest request)
            throws IOException, InterruptedException {

        String json = """
                {
                    "name": "%s",
                    "address": "%s"
                }
                """.formatted(
                escapeJson(request.getFullName()),
                escapeJson(request.getAddress())
        );

        String responseBody = post(
                "/api/clients/individual-clients/create-individual-client",
                json
        );

        return extractLong(responseBody, "clientId");
    }

    private void createClientSuperAdmin(
            IndividualClientRegistrationRequest request,
            Long clientId
    ) throws IOException, InterruptedException {

        String json = """
                {
                    "firstName": "%s",
                    "lastName": "%s",
                    "password": "%s",
                    "email": "%s",
                    "phoneNumber": "%s",
                    "birthDate": "%s",
                    "gender": "%s",
                    "clientId": %d,
                    "superAdmin": true
                }
                """.formatted(
                escapeJson(request.getFirstName()),
                escapeJson(request.getLastName()),
                escapeJson(request.getPassword()),
                escapeJson(request.getEmail()),
                escapeJson(request.getPhoneNumber()),
                request.getBirthDate(),
                escapeJson(request.getGender()),
                clientId
        );

        post("/api/users/client-users/create-client-user", json);
    }

    private String post(String endpoint, String json)
            throws IOException, InterruptedException {

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                httpRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException(
                    "Request failed: " + response.statusCode() + "\n" + response.body()
            );
        }

        return response.body();
    }

    private Long extractLong(String json, String fieldName) {
        Pattern pattern = Pattern.compile("\"" + fieldName + "\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new RuntimeException("Could not find " + fieldName + " in server response.");
        }

        return Long.parseLong(matcher.group(1));
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}