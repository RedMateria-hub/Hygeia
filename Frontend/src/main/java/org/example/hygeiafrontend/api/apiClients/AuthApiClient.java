package org.example.hygeiafrontend.api.apiClients;

import com.google.gson.Gson;
import org.example.hygeiafrontend.models.LoginResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AuthApiClient {

    private static final String BASE_URL = "http://localhost:8080";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public LoginResponse login(String email, String password)
            throws IOException, InterruptedException {

        String json = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(
                escapeJson(email),
                escapeJson(password)
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() == 401 || response.statusCode() == 403) {
            throw new RuntimeException("Incorrect email or password. Please check your login details and try again.");
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException(cleanLoginError(response.body()));
        }

        LoginResponse loginResponse = gson.fromJson(response.body(), LoginResponse.class);

        if (loginResponse.getToken() == null || loginResponse.getToken().isBlank()) {
            throw new RuntimeException("Login failed: server did not return a JWT token.");
        }

        return loginResponse;
    }


    private String cleanLoginError(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return "Login failed. Please try again.";
        }

        String normalized = responseBody.toLowerCase();
        if (normalized.contains("badcredentials") || normalized.contains("bad credentials")) {
            return "Incorrect email or password. Please check your login details and try again.";
        }

        return "Login failed: " + responseBody;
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