package org.example.hygeiafrontend.api.apiClients;

import org.example.hygeiafrontend.api.requests.CompanyClientRegistrationRequest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CompanyClientRegistrationApiClient {

    private static final String BASE_URL = "http://localhost:8080";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public void registerCompanyClientWithSuperAdmin(CompanyClientRegistrationRequest request)
            throws IOException, InterruptedException {

        Long clientId = createCompanyClient(request);
        createClientSuperAdmin(request, clientId);
    }

    private Long createCompanyClient(CompanyClientRegistrationRequest request)
            throws IOException, InterruptedException {

        String json = """
                {
                    "name": "%s",
                    "addresses": %s
                }
                """.formatted(
                escapeJson(request.getCompanyName()),
                addressesJsonArray(request.getAddresses())
        );

        String responseBody = post(
                "/api/clients/company-clients/create-company-client",
                json
        );

        return extractLong(responseBody, "clientId");
    }

    private void createClientSuperAdmin(
            CompanyClientRegistrationRequest request,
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

    private String addressesJsonArray(List<String> addresses) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < addresses.size(); i++) {
            builder.append("\"")
                    .append(escapeJson(addresses.get(i)))
                    .append("\"");

            if (i < addresses.size() - 1) {
                builder.append(", ");
            }
        }
        builder.append("]");
        return builder.toString();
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