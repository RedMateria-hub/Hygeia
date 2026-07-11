package org.example.hygeiafrontend.api.apiClients;

import org.example.hygeiafrontend.api.requests.EmployeeRegistrationRequest;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class EmployeeRegistrationApiClient {

    private static final String BASE_URL = "http://localhost:8080";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public void registerEmployee(EmployeeRegistrationRequest request)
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
                    "employeeType": "%s",
                    "employeeStatus": "Active"
                }
                """.formatted(
                escapeJson(request.getFirstName()),
                escapeJson(request.getLastName()),
                escapeJson(request.getPassword()),
                escapeJson(request.getEmail()),
                escapeJson(request.getPhoneNumber()),
                request.getBirthDate(),
                escapeJson(request.getGender()),
                escapeJson(request.getEmployeeType())
        );

        post("/api/users/employees/create-employee", json);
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

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}