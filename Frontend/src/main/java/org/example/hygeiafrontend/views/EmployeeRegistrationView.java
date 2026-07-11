package org.example.hygeiafrontend.views;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.example.hygeiafrontend.api.apiClients.EmployeeRegistrationApiClient;
import org.example.hygeiafrontend.api.requests.EmployeeRegistrationRequest;

import java.time.LocalDate;

public class EmployeeRegistrationView {

    private final BorderPane root;

    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final TextField emailField = new TextField();
    private final TextField phoneNumberField = new TextField();
    private final DatePicker birthDatePicker = new DatePicker();
    private final ComboBox<String> genderComboBox = new ComboBox<>();
    private final ComboBox<String> employeeTypeComboBox = new ComboBox<>();

    private final Label statusLabel = new Label("Status: Active");
    private final Label messageLabel = new Label();

    private final Button createButton = new Button("Create Employee Account");

    private final EmployeeRegistrationApiClient apiClient =
            new EmployeeRegistrationApiClient();

    public EmployeeRegistrationView(Runnable onBack, Runnable onSuccess) {
        root = new BorderPane();
        root.getStyleClass().add("home-root");

        Button backButton = new Button("← Back");
        backButton.getStyleClass().add("back-button");
        backButton.setOnAction(event -> onBack.run());

        HBox topBar = new HBox(backButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(24, 32, 0, 32));

        VBox card = new VBox(20);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(35));
        card.getStyleClass().add("form-card");

        Label title = new Label("Create Employee");
        title.getStyleClass().add("form-title");

        Label subtitle = new Label("Create an employee account. The employee status is automatically Active.");
        subtitle.getStyleClass().add("app-subtitle");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(18);
        formGrid.setVgap(14);
        formGrid.setAlignment(Pos.CENTER);

        configureFields();
        addFormRows(formGrid);

        messageLabel.getStyleClass().add("error-label");
        messageLabel.setWrapText(true);

        createButton.getStyleClass().add("primary-button");
        createButton.setMaxWidth(320);
        createButton.setOnAction(event -> createEmployeeAccount(onSuccess));

        card.getChildren().addAll(
                title,
                subtitle,
                formGrid,
                messageLabel,
                createButton
        );

        ScrollPane scrollPane = new ScrollPane(card);
        scrollPane.setFitToWidth(true);
        scrollPane.setPadding(new Insets(20, 0, 30, 0));
        scrollPane.getStyleClass().add("transparent-scroll-pane");

        root.setTop(topBar);
        root.setCenter(scrollPane);
    }

    private void configureFields() {
        firstNameField.setPromptText("First name");
        lastNameField.setPromptText("Last name");
        passwordField.setPromptText("Password");
        emailField.setPromptText("Email");
        phoneNumberField.setPromptText("Phone number");
        birthDatePicker.setPromptText("Birth date");

        genderComboBox.getItems().addAll("MALE", "FEMALE");
        genderComboBox.setPromptText("Gender");

        employeeTypeComboBox.getItems().addAll(
                "Doctor",
                "Nurse",
                "Caretaker"
        );
        employeeTypeComboBox.setPromptText("Employee type");

        statusLabel.getStyleClass().add("success-label");

        firstNameField.getStyleClass().add("form-field");
        lastNameField.getStyleClass().add("form-field");
        passwordField.getStyleClass().add("form-field");
        emailField.getStyleClass().add("form-field");
        phoneNumberField.getStyleClass().add("form-field");
        birthDatePicker.getStyleClass().add("form-field");
        genderComboBox.getStyleClass().add("form-field");
        employeeTypeComboBox.getStyleClass().add("form-field");

        firstNameField.setMaxWidth(Double.MAX_VALUE);
        lastNameField.setMaxWidth(Double.MAX_VALUE);
        passwordField.setMaxWidth(Double.MAX_VALUE);
        emailField.setMaxWidth(Double.MAX_VALUE);
        phoneNumberField.setMaxWidth(Double.MAX_VALUE);
        birthDatePicker.setMaxWidth(Double.MAX_VALUE);
        genderComboBox.setMaxWidth(Double.MAX_VALUE);
        employeeTypeComboBox.setMaxWidth(Double.MAX_VALUE);
    }

    private void addFormRows(GridPane grid) {
        int row = 0;

        Label employeeSection = sectionLabel("Employee Details");
        grid.add(employeeSection, 0, row++, 2, 1);

        addRow(grid, row++, "Employee type", employeeTypeComboBox);
        addRow(grid, row++, "Status", statusLabel);

        Label userSection = sectionLabel("Account Details");
        grid.add(userSection, 0, row++, 2, 1);

        addRow(grid, row++, "First name", firstNameField);
        addRow(grid, row++, "Last name", lastNameField);
        addRow(grid, row++, "Password", passwordField);
        addRow(grid, row++, "Email", emailField);
        addRow(grid, row++, "Phone number", phoneNumberField);
        addRow(grid, row++, "Birth date", birthDatePicker);
        addRow(grid, row, "Gender", genderComboBox);

        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(140);

        ColumnConstraints fieldColumn = new ColumnConstraints();
        fieldColumn.setMinWidth(340);
        fieldColumn.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(labelColumn, fieldColumn);
    }

    private void addRow(GridPane grid, int row, String labelText, Control field) {
        Label label = new Label(labelText);
        label.getStyleClass().add("form-label");

        grid.add(label, 0, row);
        grid.add(field, 1, row);
    }

    private void addRow(GridPane grid, int row, String labelText, Label valueLabel) {
        Label label = new Label(labelText);
        label.getStyleClass().add("form-label");

        grid.add(label, 0, row);
        grid.add(valueLabel, 1, row);
    }

    private Label sectionLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-label");
        return label;
    }

    private void createEmployeeAccount(Runnable onSuccess) {
        String validationError = validateForm();

        if (validationError != null) {
            showError(validationError);
            return;
        }

        EmployeeRegistrationRequest request =
                new EmployeeRegistrationRequest(
                        firstNameField.getText().trim(),
                        lastNameField.getText().trim(),
                        passwordField.getText(),
                        emailField.getText().trim(),
                        phoneNumberField.getText().trim(),
                        birthDatePicker.getValue(),
                        genderComboBox.getValue(),
                        employeeTypeComboBox.getValue()
                );

        createButton.setDisable(true);

        messageLabel.setText("Creating employee account...");
        messageLabel.getStyleClass().remove("error-label");
        messageLabel.getStyleClass().remove("success-label");
        messageLabel.getStyleClass().add("info-label");

        Thread thread = new Thread(() -> {
            try {
                apiClient.registerEmployee(request);

                Platform.runLater(() -> {
                    messageLabel.setText("Employee account created successfully.");
                    messageLabel.getStyleClass().remove("error-label");
                    messageLabel.getStyleClass().remove("info-label");
                    messageLabel.getStyleClass().add("success-label");

                    onSuccess.run();
                });
            } catch (Exception exception) {
                Platform.runLater(() -> {
                    createButton.setDisable(false);
                    showError(exception.getMessage());
                });
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private String validateForm() {
        if (employeeTypeComboBox.getValue() == null) {
            return "Employee type is required.";
        }

        if (isBlank(firstNameField.getText())) {
            return "First name is required.";
        }

        if (isBlank(lastNameField.getText())) {
            return "Last name is required.";
        }

        if (isBlank(passwordField.getText())) {
            return "Password is required.";
        }

        if (isBlank(emailField.getText())) {
            return "Email is required.";
        }

        if (!emailField.getText().contains("@")) {
            return "Please enter a valid email address.";
        }

        if (isBlank(phoneNumberField.getText())) {
            return "Phone number is required.";
        }

        LocalDate birthDate = birthDatePicker.getValue();

        if (birthDate == null) {
            return "Birth date is required.";
        }

        if (birthDate.isAfter(LocalDate.now())) {
            return "Birth date cannot be in the future.";
        }

        if (genderComboBox.getValue() == null) {
            return "Gender is required.";
        }

        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void showError(String message) {
        messageLabel.setText(message);
        messageLabel.getStyleClass().remove("success-label");
        messageLabel.getStyleClass().remove("info-label");
        messageLabel.getStyleClass().add("error-label");
    }

    public Parent getView() {
        return root;
    }
}