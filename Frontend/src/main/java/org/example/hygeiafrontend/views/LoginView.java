package org.example.hygeiafrontend.views;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.example.hygeiafrontend.api.apiClients.AuthApiClient;
import org.example.hygeiafrontend.models.LoginResponse;

import java.util.function.Consumer;

public class LoginView {

    private final BorderPane root;

    private final TextField emailField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label messageLabel = new Label();
    private final Button loginButton = new Button("Log In");

    private final AuthApiClient authApiClient = new AuthApiClient();

    public LoginView(Runnable onBack, Consumer<LoginResponse> onLoginSuccess) {
        root = new BorderPane();
        root.getStyleClass().add("home-root");

        Button backButton = new Button("← Back");
        backButton.getStyleClass().add("back-button");
        backButton.setOnAction(event -> onBack.run());

        HBox topBar = new HBox(backButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(24, 32, 0, 32));

        VBox card = new VBox(22);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(45));
        card.getStyleClass().add("home-card");

        Label title = new Label("User Login");
        title.getStyleClass().add("form-title");

        Label subtitle = new Label("Log in to manage your dashboard.");
        subtitle.getStyleClass().add("app-subtitle");

        emailField.setPromptText("Email");
        passwordField.setPromptText("Password");

        emailField.getStyleClass().add("form-field");
        passwordField.getStyleClass().add("form-field");

        emailField.setMaxWidth(340);
        passwordField.setMaxWidth(340);

        messageLabel.getStyleClass().add("error-label");
        messageLabel.setWrapText(true);

        loginButton.getStyleClass().add("primary-button");
        loginButton.setMaxWidth(240);
        loginButton.setOnAction(event -> login(onLoginSuccess));

        card.getChildren().addAll(
                title,
                subtitle,
                emailField,
                passwordField,
                messageLabel,
                loginButton
        );

        root.setTop(topBar);
        root.setCenter(card);
    }

    private void login(Consumer<LoginResponse> onLoginSuccess) {
        if (emailField.getText().trim().isEmpty()) {
            showError("Email is required.");
            return;
        }

        if (passwordField.getText().isEmpty()) {
            showError("Password is required.");
            return;
        }

        loginButton.setDisable(true);
        messageLabel.setText("Logging in...");

        Thread thread = new Thread(() -> {
            try {
                LoginResponse response = authApiClient.login(
                        emailField.getText().trim(),
                        passwordField.getText()
                );

                Platform.runLater(() -> onLoginSuccess.accept(response));
            } catch (Exception exception) {
                Platform.runLater(() -> {
                    loginButton.setDisable(false);
                    showError(toFriendlyLoginMessage(exception));
                });
            }
        });

        thread.setDaemon(true);
        thread.start();
    }


    private String toFriendlyLoginMessage(Exception exception) {
        String message = exception == null ? null : exception.getMessage();
        if (message == null || message.isBlank()) {
            return "Login failed. Please try again.";
        }

        String normalized = message.toLowerCase();
        if (normalized.contains("badcredentials") || normalized.contains("bad credentials") || normalized.contains("401") || normalized.contains("403")) {
            return "Incorrect email or password. Please check your login details and try again.";
        }

        return message;
    }

    private void showError(String message) {
        messageLabel.setText(message);
    }

    public Parent getView() {
        return root;
    }
}