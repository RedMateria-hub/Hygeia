package org.example.hygeiafrontend.views;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import org.example.hygeiafrontend.api.apiClients.ClientDashboardApiClient;
import org.example.hygeiafrontend.api.requests.ShiftCreateRequest;
import org.example.hygeiafrontend.models.*;
import org.example.hygeiafrontend.views.components.ConversationMessageCellFactory;
import org.example.hygeiafrontend.views.components.ProfilePictureViewFactory;

import java.io.File;
import java.nio.file.Path;

import java.time.LocalDate;

import java.time.LocalTime;

import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ClientUserDashboardView {

    private static final double COMBO_BOX_WIDTH = 340;

    private final BorderPane root;

    private final LoginResponse loggedInClientUser;
    private final ClientDashboardApiClient apiClient;
    private String currentProfilePictureUrl;
    private final StackPane headerAvatarContainer = new StackPane();
    private final HBox selectedRecipientProfileBox = new HBox(8);

    private final ListView<EmployeeSummary> employeesList = new ListView<>();
    private final ListView<AgencySummary> agenciesList = new ListView<>();
    private final ListView<ConversationSummary> conversationsList = new ListView<>();
    private final ListView<MessageSummary> messagesList = new ListView<>();
    private final ListView<ShiftSummary> shiftsList = new ListView<>();
    private final ListView<ClientUserSummary> clientUsersList = new ListView<>();

    private final TextField newUserFirstNameField = new TextField();
    private final TextField newUserLastNameField = new TextField();
    private final PasswordField newUserPasswordField = new PasswordField();
    private final TextField newUserEmailField = new TextField();
    private final TextField newUserPhoneField = new TextField();
    private final DatePicker newUserBirthDatePicker = new DatePicker();
    private final ComboBox<String> newUserGenderComboBox = new ComboBox<>();
    private final CheckBox newUserSuperAdminCheckBox = new CheckBox("Make this user a company super admin");
    private final Label clientUsersMessageLabel = new Label();

    private final ComboBox<Object> recipientComboBox = new ComboBox<>();
    private final TextArea messageArea = new TextArea();
    private final Label conversationMessageLabel = new Label();
    private final ListView<Path> selectedAttachmentPaths = new ListView<>();

    private final TextField shiftAddressField = new TextField();
    private final DatePicker shiftDatePicker = new DatePicker();
    private final TextField shiftStartTimeField = new TextField();
    private final TextField shiftEndTimeField = new TextField();
    private final TextField shiftPayField = new TextField();
    private final TextField shiftDepartmentField = new TextField();
    private final Label shiftMessageLabel = new Label();

    public ClientUserDashboardView(LoginResponse loggedInClientUser, Runnable onLogout) {
        this.loggedInClientUser = loggedInClientUser;
        this.apiClient = new ClientDashboardApiClient(loggedInClientUser.getAuthorizationHeader());
        this.currentProfilePictureUrl = loggedInClientUser.getProfilePictureUrl();

        root = new BorderPane();
        root.getStyleClass().add("home-root");

        root.setTop(createHeader(onLogout));
        root.setCenter(createContent());

        configureConversationSelection();
        configureMessageCellFactory();
        loadDashboardData();
    }

    private Parent createHeader(Runnable onLogout) {
        Label title = new Label("Welcome, " + loggedInClientUser.getFullName());
        title.getStyleClass().add("form-title");

        String clientTypeText = loggedInClientUser.getClientType() == null || loggedInClientUser.getClientType().isBlank()
                ? ""
                : " | Type: " + loggedInClientUser.getClientType();
        String superAdminText = loggedInClientUser.isClientSuperAdmin() ? " | Super Admin" : "";
        String clientName = loggedInClientUser.getClientName().isBlank() ? "" : " - " + loggedInClientUser.getClientName();
        Label clientLabel = new Label("Client ID: " + loggedInClientUser.getClientId() + clientName + clientTypeText + superAdminText);

        clientLabel.getStyleClass().add("app-subtitle");

        VBox titleBox = new VBox(4, title, clientLabel);

        updateHeaderProfilePicture(currentProfilePictureUrl);

        Button uploadPictureButton = new Button("Upload Picture");
        uploadPictureButton.getStyleClass().add("secondary-button");
        uploadPictureButton.setOnAction(event -> chooseProfilePicture());

        Button removePictureButton = new Button("Remove Picture");
        removePictureButton.getStyleClass().add("secondary-button");
        removePictureButton.setOnAction(event -> removeProfilePicture());

        VBox pictureButtons = new VBox(8, uploadPictureButton, removePictureButton);

        Button logoutButton = new Button("Log Out");
        logoutButton.getStyleClass().add("secondary-button");
        logoutButton.setOnAction(event -> onLogout.run());

        HBox header = new HBox(20, headerAvatarContainer, titleBox, pictureButtons, logoutButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(24, 32, 20, 32));
        HBox.setHgrow(titleBox, Priority.ALWAYS);

        return header;
    }

    private Parent createContent() {
        TabPane tabPane = new TabPane();

        Tab overviewTab = new Tab("Overview");
        overviewTab.setClosable(false);
        overviewTab.setContent(createOverviewTab());

        Tab shiftsTab = new Tab("Shifts");
        shiftsTab.setClosable(false);
        shiftsTab.setContent(createShiftsTab());

        Tab conversationsTab = new Tab("Conversations");
        conversationsTab.setClosable(false);
        conversationsTab.setContent(createConversationsTab());

        tabPane.getTabs().addAll(overviewTab, shiftsTab, conversationsTab);

        if (loggedInClientUser.canOpenCompanyUsersTab()) {
            Tab usersTab = new Tab("Company Users");
            usersTab.setClosable(false);
            usersTab.setContent(createCompanyUsersTab());
            tabPane.getTabs().add(usersTab);
        }

        return tabPane;
    }

    private Parent createCompanyUsersTab() {
        VBox usersBox = new VBox(12);
        usersBox.setPadding(new Insets(24));
        usersBox.getStyleClass().add("dashboard-card");

        Label usersTitle = new Label("Company Client Users");
        usersTitle.getStyleClass().add("section-label");

        clientUsersList.setPrefHeight(430);
        clientUsersList.setPlaceholder(new Label("No users found for this company client."));
        usersBox.getChildren().addAll(usersTitle, clientUsersList);

        VBox createBox = new VBox(14);
        createBox.setPadding(new Insets(24));
        createBox.getStyleClass().add("dashboard-card");

        Label createTitle = new Label("Create New Company User");
        createTitle.getStyleClass().add("section-label");

        newUserFirstNameField.setPromptText("First name");
        newUserLastNameField.setPromptText("Last name");
        newUserPasswordField.setPromptText("Password");
        newUserEmailField.setPromptText("Email");
        newUserPhoneField.setPromptText("Phone number");
        newUserBirthDatePicker.setPromptText("Birth date");
        newUserGenderComboBox.setPromptText("Gender");
        newUserGenderComboBox.setItems(FXCollections.observableArrayList("MALE", "FEMALE"));
        configureStableComboBox(newUserGenderComboBox);

        newUserFirstNameField.getStyleClass().add("form-field");
        newUserLastNameField.getStyleClass().add("form-field");
        newUserPasswordField.getStyleClass().add("form-field");
        newUserEmailField.getStyleClass().add("form-field");
        newUserPhoneField.getStyleClass().add("form-field");
        newUserBirthDatePicker.getStyleClass().add("form-field");
        clientUsersMessageLabel.getStyleClass().add("error-label");
        clientUsersMessageLabel.setWrapText(true);
        clientUsersMessageLabel.setMinWidth(0);
        clientUsersMessageLabel.setPrefWidth(COMBO_BOX_WIDTH);
        clientUsersMessageLabel.setMaxWidth(COMBO_BOX_WIDTH);

        Label note = new Label("Only company client super admins can create more users for this company client.");
        note.getStyleClass().add("helper-text");
        note.setWrapText(true);
        note.setMinWidth(0);
        note.setPrefWidth(COMBO_BOX_WIDTH);
        note.setMaxWidth(COMBO_BOX_WIDTH);

        Button createUserButton = new Button("Create Company User");
        createUserButton.getStyleClass().add("primary-button");
        createUserButton.setOnAction(event -> createCompanyClientUser());

        newUserFirstNameField.setMaxWidth(COMBO_BOX_WIDTH);
        newUserLastNameField.setMaxWidth(COMBO_BOX_WIDTH);
        newUserPasswordField.setMaxWidth(COMBO_BOX_WIDTH);
        newUserEmailField.setMaxWidth(COMBO_BOX_WIDTH);
        newUserPhoneField.setMaxWidth(COMBO_BOX_WIDTH);
        newUserBirthDatePicker.setMaxWidth(COMBO_BOX_WIDTH);
        newUserGenderComboBox.setMaxWidth(COMBO_BOX_WIDTH);
        createUserButton.setMaxWidth(COMBO_BOX_WIDTH);

        createBox.setMinWidth(420);
        createBox.setPrefWidth(420);
        createBox.setMaxWidth(420);

        usersBox.setMinWidth(420);
        usersBox.setPrefWidth(520);
        usersBox.setMaxWidth(Double.MAX_VALUE);

        clientUsersList.setMinWidth(360);
        clientUsersList.setPrefWidth(500);
        clientUsersList.setMaxWidth(Double.MAX_VALUE);

        createBox.getChildren().addAll(
                createTitle,
                newUserFirstNameField,
                newUserLastNameField,
                newUserPasswordField,
                newUserEmailField,
                newUserPhoneField,
                newUserBirthDatePicker,
                newUserGenderComboBox,
                newUserSuperAdminCheckBox,
                note,
                createUserButton,
                clientUsersMessageLabel
        );

        HBox content = new HBox(24, usersBox, createBox);
        content.setPadding(new Insets(24));

        HBox.setHgrow(usersBox, Priority.ALWAYS);
        HBox.setHgrow(createBox, Priority.NEVER);

        return content;
    }

    private Parent createShiftsTab() {
        VBox shiftsBox = new VBox(12);
        shiftsBox.setPadding(new Insets(24));
        shiftsBox.getStyleClass().add("dashboard-card");

        Label shiftsTitle = new Label("Client Shifts");
        shiftsTitle.getStyleClass().add("section-label");

        shiftsList.setPrefHeight(430);

        shiftsBox.getChildren().addAll(shiftsTitle, shiftsList);

        VBox createBox = new VBox(14);
        createBox.setPadding(new Insets(24));
        createBox.getStyleClass().add("dashboard-card");

        Label createTitle = new Label("Create New Shift");
        createTitle.getStyleClass().add("section-label");

        shiftAddressField.setPromptText("Address");
        shiftDatePicker.setPromptText("Date");
        shiftStartTimeField.setPromptText("Start time, example: 08:00");
        shiftEndTimeField.setPromptText("End time, example: 16:00");
        shiftPayField.setPromptText("Pay, example: 150.00");
        shiftDepartmentField.setPromptText("Department");

        shiftAddressField.getStyleClass().add("form-field");
        shiftDatePicker.getStyleClass().add("form-field");
        shiftStartTimeField.getStyleClass().add("form-field");
        shiftEndTimeField.getStyleClass().add("form-field");
        shiftPayField.getStyleClass().add("form-field");
        shiftDepartmentField.getStyleClass().add("form-field");
        shiftMessageLabel.getStyleClass().add("error-label");
        shiftMessageLabel.setWrapText(true);

        Button createShiftButton = new Button("Create Pending Shift");
        createShiftButton.getStyleClass().add("primary-button");
        createShiftButton.setOnAction(event -> createShift());

        Label noteLabel = new Label("New shifts are automatically created with Pending status.");
        noteLabel.getStyleClass().add("helper-text");
        noteLabel.setWrapText(true);

        createBox.getChildren().addAll(
                createTitle,
                shiftAddressField,
                shiftDatePicker,
                shiftStartTimeField,
                shiftEndTimeField,
                shiftPayField,
                shiftDepartmentField,
                noteLabel,
                createShiftButton,
                shiftMessageLabel
        );

        HBox content = new HBox(24, shiftsBox, createBox);
        content.setPadding(new Insets(24));

        HBox.setHgrow(shiftsBox, Priority.ALWAYS);
        HBox.setHgrow(createBox, Priority.ALWAYS);

        return content;
    }

    private void createShift() {
        String validationError = validateShiftForm();

        if (validationError != null) {
            shiftMessageLabel.setText(validationError);
            return;
        }

        ShiftCreateRequest request;

        try {
            request = new ShiftCreateRequest(
                    loggedInClientUser.getClientId(),
                    shiftAddressField.getText().trim(),
                    shiftDatePicker.getValue(),
                    LocalTime.parse(shiftStartTimeField.getText().trim()),
                    LocalTime.parse(shiftEndTimeField.getText().trim()),
                    shiftPayField.getText().trim(),
                    shiftDepartmentField.getText().trim()
            );
        } catch (DateTimeParseException exception) {
            shiftMessageLabel.setText("Time must use HH:mm format, for example 08:00.");
            return;
        }

        shiftMessageLabel.setText("Creating pending shift...");

        Thread thread = new Thread(() -> {
            try {
                apiClient.createShift(request);

                List<ShiftSummary> shifts =
                        apiClient.getClientShifts(loggedInClientUser.getClientId());

                Platform.runLater(() -> {
                    shiftsList.setItems(FXCollections.observableArrayList(shifts));
                    clearShiftForm();
                    shiftMessageLabel.setText("Pending shift created successfully.");
                });
            } catch (Exception exception) {
                Platform.runLater(() -> shiftMessageLabel.setText(exception.getMessage()));
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private String validateShiftForm() {
        if (shiftAddressField.getText().trim().isEmpty()) {
            return "Address is required.";
        }

        if (shiftDatePicker.getValue() == null) {
            return "Date is required.";
        }

        if (shiftDatePicker.getValue().isBefore(LocalDate.now())) {
            return "Shift date cannot be in the past.";
        }

        if (shiftStartTimeField.getText().trim().isEmpty()) {
            return "Start time is required.";
        }

        if (shiftEndTimeField.getText().trim().isEmpty()) {
            return "End time is required.";
        }

        if (shiftPayField.getText().trim().isEmpty()) {
            return "Pay is required.";
        }

        if (shiftDepartmentField.getText().trim().isEmpty()) {
            return "Department is required.";
        }


        try {
            LocalTime startTime = LocalTime.parse(shiftStartTimeField.getText().trim());
            LocalTime endTime = LocalTime.parse(shiftEndTimeField.getText().trim());

            if (!endTime.isAfter(startTime)) {
                return "End time must be after start time.";
            }
        } catch (DateTimeParseException exception) {
            return "Time must use HH:mm format, for example 08:00.";
        }

        try {
            double pay = Double.parseDouble(shiftPayField.getText().trim());

            if (pay <= 0) {
                return "Pay must be greater than 0.";
            }
        } catch (NumberFormatException exception) {
            return "Pay must be a valid number.";
        }

        return null;
    }

    private void clearShiftForm() {
        shiftAddressField.clear();
        shiftDatePicker.setValue(null);
        shiftStartTimeField.clear();
        shiftEndTimeField.clear();
        shiftPayField.clear();
        shiftDepartmentField.clear();
    }

    private Parent createOverviewTab() {
        VBox employeesBox = new VBox(12);
        employeesBox.setPadding(new Insets(24));
        employeesBox.getStyleClass().add("dashboard-card");

        Label employeesTitle = new Label("Client Employees");
        employeesTitle.getStyleClass().add("section-label");

        employeesList.setPrefHeight(340);
        employeesBox.getChildren().addAll(employeesTitle, employeesList);

        VBox agenciesBox = new VBox(12);
        agenciesBox.setPadding(new Insets(24));
        agenciesBox.getStyleClass().add("dashboard-card");

        Label agenciesTitle = new Label("Client Agencies");
        agenciesTitle.getStyleClass().add("section-label");

        agenciesList.setPrefHeight(340);
        agenciesBox.getChildren().addAll(agenciesTitle, agenciesList);

        HBox content = new HBox(24, employeesBox, agenciesBox);
        content.setPadding(new Insets(24));

        HBox.setHgrow(employeesBox, Priority.ALWAYS);
        HBox.setHgrow(agenciesBox, Priority.ALWAYS);

        return content;
    }

    private Parent createConversationsTab() {
        conversationsList.setPrefWidth(300);
        conversationsList.setPlaceholder(new Label("No conversations yet."));

        Label conversationsTitle = new Label("Conversations");
        conversationsTitle.getStyleClass().add("section-label");

        VBox conversationsBox = new VBox(12, conversationsTitle, conversationsList);
        conversationsBox.setPadding(new Insets(20));
        conversationsBox.setPrefWidth(330);
        conversationsBox.getStyleClass().add("dashboard-card");
        VBox.setVgrow(conversationsList, Priority.ALWAYS);

        Label messagesTitle = new Label("Messages");
        messagesTitle.getStyleClass().add("section-label");

        messagesList.setPlaceholder(new Label("Choose a conversation or send a new message."));
        messagesList.getStyleClass().add("messages-list");
        VBox.setVgrow(messagesList, Priority.ALWAYS);

        recipientComboBox.setPromptText("Choose recipient");
        configureStableComboBox(recipientComboBox);

        messageArea.setPromptText("Write your message...");
        messageArea.setPrefRowCount(3);
        messageArea.setWrapText(true);

        Button attachButton = new Button("Attach files/images");
        attachButton.getStyleClass().add("secondary-button");
        attachButton.setOnAction(event -> chooseAttachments());

        Button clearAttachmentsButton = new Button("Clear attachments");
        clearAttachmentsButton.getStyleClass().add("secondary-button");
        clearAttachmentsButton.setOnAction(event -> selectedAttachmentPaths.getItems().clear());

        HBox attachmentButtons = new HBox(10, attachButton, clearAttachmentsButton);
        attachmentButtons.setAlignment(Pos.CENTER_LEFT);

        selectedAttachmentPaths.setPrefHeight(80);
        selectedAttachmentPaths.setPlaceholder(new Label("No files selected."));
        selectedAttachmentPaths.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Path item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getFileName().toString());
            }
        });

        Button sendButton = new Button("Send");
        sendButton.getStyleClass().add("primary-button");
        sendButton.setMaxWidth(Double.MAX_VALUE);
        sendButton.setOnAction(event -> sendMessage());

        conversationMessageLabel.getStyleClass().add("error-label");
        conversationMessageLabel.setWrapText(true);

        selectedRecipientProfileBox.setAlignment(Pos.CENTER_LEFT);
        updateSelectedRecipientProfile(null);

        VBox composerBox = new VBox(
                10,
                recipientComboBox,
                selectedRecipientProfileBox,
                messageArea,
                attachmentButtons,
                selectedAttachmentPaths,
                sendButton,
                conversationMessageLabel
        );
        composerBox.setPadding(new Insets(14));
        composerBox.getStyleClass().add("composer-box");

        VBox chatBox = new VBox(12, messagesTitle, messagesList, composerBox);
        chatBox.setPadding(new Insets(20));
        chatBox.getStyleClass().add("dashboard-card");
        VBox.setVgrow(messagesList, Priority.ALWAYS);

        HBox content = new HBox(20, conversationsBox, chatBox);
        content.setPadding(new Insets(24));
        HBox.setHgrow(chatBox, Priority.ALWAYS);

        return content;
    }

    private void configureConversationSelection() {
        conversationsList.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, selectedConversation) -> {
                    if (selectedConversation != null) {
                        loadMessages(selectedConversation.getConversationId());
                    }
                });

        recipientComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selectedRecipient) ->
                updateSelectedRecipientProfile(selectedRecipient)
        );
    }

    private void updateHeaderProfilePicture(String profilePictureUrl) {
        headerAvatarContainer.getChildren().setAll(ProfilePictureViewFactory.avatar(profilePictureUrl, 64));
    }

    private void updateSelectedRecipientProfile(Object selectedRecipient) {
        selectedRecipientProfileBox.getChildren().clear();

        if (selectedRecipient == null) {
            Label helper = new Label("Choose a recipient to see their profile picture.");
            helper.getStyleClass().add("helper-text");
            selectedRecipientProfileBox.getChildren().add(helper);
            return;
        }

        Label nameLabel = new Label("Selected: " + selectedRecipient.toString());
        nameLabel.getStyleClass().add("helper-text");
        selectedRecipientProfileBox.getChildren().addAll(
                ProfilePictureViewFactory.avatar(ProfilePictureViewFactory.profilePictureUrlOf(selectedRecipient), 42),
                nameLabel
        );
    }

    private void chooseProfilePicture() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose profile picture");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(root.getScene() == null ? null : root.getScene().getWindow());
        if (selectedFile == null) {
            return;
        }

        Thread thread = new Thread(() -> {
            try {
                apiClient.uploadMyProfilePicture(selectedFile.toPath());
                currentProfilePictureUrl = selectedFile.toURI().toString();
                Platform.runLater(() -> {
                    updateHeaderProfilePicture(currentProfilePictureUrl);
                    conversationMessageLabel.setText("Profile picture updated.");
                    loadDashboardData();
                });
            } catch (Exception exception) {
                Platform.runLater(() -> conversationMessageLabel.setText(exception.getMessage()));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void removeProfilePicture() {
        Thread thread = new Thread(() -> {
            try {
                apiClient.removeMyProfilePicture();
                currentProfilePictureUrl = "";
                Platform.runLater(() -> {
                    updateHeaderProfilePicture(currentProfilePictureUrl);
                    conversationMessageLabel.setText("Profile picture removed.");
                    loadDashboardData();
                });
            } catch (Exception exception) {
                Platform.runLater(() -> conversationMessageLabel.setText(exception.getMessage()));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void configureMessageCellFactory() {
        messagesList.setCellFactory(list -> ConversationMessageCellFactory.create(
                loggedInClientUser.getUserId(),
                attachmentId -> {
                    try {
                        return apiClient.downloadAttachment(attachmentId);
                    } catch (Exception exception) {
                        throw new RuntimeException(exception);
                    }
                },
                (attachmentId, fileName) -> {
                    try {
                        return apiClient.downloadAttachmentToFile(attachmentId, fileName);
                    } catch (Exception exception) {
                        throw new RuntimeException(exception);
                    }
                },
                conversationMessageLabel
        ));
    }

    private void chooseAttachments() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose files or images");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Supported files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.pdf", "*.docx"),
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.docx")
        );

        List<File> selectedFiles = fileChooser.showOpenMultipleDialog(root.getScene().getWindow());
        if (selectedFiles == null || selectedFiles.isEmpty()) {
            return;
        }

        for (File file : selectedFiles) {
            Path path = file.toPath();
            if (!selectedAttachmentPaths.getItems().contains(path)) {
                selectedAttachmentPaths.getItems().add(path);
            }
        }
    }

    private void loadDashboardData() {
        Thread thread = new Thread(() -> {
            try {
                Long clientId = loggedInClientUser.getClientId();

                List<EmployeeSummary> employees = apiClient.getClientEmployees(clientId);
                List<AgencySummary> agencies = apiClient.getClientAgencies(clientId);
                List<ShiftSummary> shifts = apiClient.getClientShifts(clientId);
                List<ClientUserSummary> clientUsers = apiClient.getClientUsers(clientId);
                List<AgencyAdminSummary> agencyAdmins = apiClient.getAgencyAdminsForClient(clientId);
                List<ConversationSummary> conversations =
                        apiClient.getConversationsForUser(loggedInClientUser.getUserId());

                List<Object> recipients = new ArrayList<>();

                recipients.addAll(employees);
                recipients.addAll(agencyAdmins);

                for (ClientUserSummary clientUser : clientUsers) {
                    if (!clientUser.getUserId().equals(loggedInClientUser.getUserId())) {
                        recipients.add(clientUser);
                    }
                }

                Platform.runLater(() -> {
                    employeesList.setItems(FXCollections.observableArrayList(employees));
                    agenciesList.setItems(FXCollections.observableArrayList(agencies));
                    shiftsList.setItems(FXCollections.observableArrayList(shifts));
                    clientUsersList.setItems(FXCollections.observableArrayList(clientUsers));
                    conversationsList.setItems(FXCollections.observableArrayList(conversations));
                    recipientComboBox.setItems(FXCollections.observableArrayList(recipients));
                });

            } catch (Exception exception) {
                Platform.runLater(() -> conversationMessageLabel.setText(exception.getMessage()));
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private void loadMessages(Long conversationId) {
        Thread thread = new Thread(() -> {
            try {
                List<MessageSummary> messages = apiClient.getMessages(conversationId);

                Platform.runLater(() ->
                        messagesList.setItems(FXCollections.observableArrayList(messages))
                );
            } catch (Exception exception) {
                Platform.runLater(() -> conversationMessageLabel.setText(exception.getMessage()));
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private void createCompanyClientUser() {
        if (!loggedInClientUser.canOpenCompanyUsersTab()) {
            clientUsersMessageLabel.setText("Only company client super admins can create company users.");
            return;
        }

        if (newUserFirstNameField.getText().trim().isEmpty()
                || newUserLastNameField.getText().trim().isEmpty()
                || newUserPasswordField.getText().trim().isEmpty()
                || newUserEmailField.getText().trim().isEmpty()
                || newUserPhoneField.getText().trim().isEmpty()
                || newUserBirthDatePicker.getValue() == null
                || newUserGenderComboBox.getValue() == null) {
            clientUsersMessageLabel.setText("Please complete all user fields.");
            return;
        }

        clientUsersMessageLabel.setText("Creating company user...");

        Thread thread = new Thread(() -> {
            try {
                apiClient.createClientUser(
                        loggedInClientUser.getClientId(),
                        newUserFirstNameField.getText().trim(),
                        newUserLastNameField.getText().trim(),
                        newUserPasswordField.getText().trim(),
                        newUserEmailField.getText().trim(),
                        newUserPhoneField.getText().trim(),
                        newUserBirthDatePicker.getValue().toString(),
                        newUserGenderComboBox.getValue(),
                        newUserSuperAdminCheckBox.isSelected()
                );

                Long clientId = loggedInClientUser.getClientId();
                List<ClientUserSummary> clientUsers = apiClient.getClientUsers(clientId);
                List<EmployeeSummary> employees = apiClient.getClientEmployees(clientId);
                List<AgencyAdminSummary> agencyAdmins = apiClient.getAgencyAdminsForClient(clientId);

                List<Object> recipients = new ArrayList<>();
                recipients.addAll(employees);
                recipients.addAll(agencyAdmins);
                for (ClientUserSummary clientUser : clientUsers) {
                    if (!clientUser.getUserId().equals(loggedInClientUser.getUserId())) {
                        recipients.add(clientUser);
                    }
                }

                Platform.runLater(() -> {
                    clientUsersList.setItems(FXCollections.observableArrayList(clientUsers));
                    recipientComboBox.setItems(FXCollections.observableArrayList(recipients));
                    clearCompanyUserForm();
                    clientUsersMessageLabel.setText("Company user created successfully.");
                });
            } catch (Exception exception) {
                Platform.runLater(() -> clientUsersMessageLabel.setText(exception.getMessage()));
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private void clearCompanyUserForm() {
        newUserFirstNameField.clear();
        newUserLastNameField.clear();
        newUserPasswordField.clear();
        newUserEmailField.clear();
        newUserPhoneField.clear();
        newUserBirthDatePicker.setValue(null);
        newUserGenderComboBox.setValue(null);
        newUserSuperAdminCheckBox.setSelected(false);
    }

    private void sendMessage() {
        Object selectedRecipient = recipientComboBox.getValue();

        if (selectedRecipient == null) {
            conversationMessageLabel.setText("Please choose a recipient.");
            return;
        }

        String messageText = messageArea.getText().trim();
        List<Path> attachments = new ArrayList<>(selectedAttachmentPaths.getItems());

        if (messageText.isEmpty() && attachments.isEmpty()) {
            conversationMessageLabel.setText("Message must contain text, files, or images.");
            return;
        }

        Long recipientUserId = getRecipientUserId(selectedRecipient);

        if (recipientUserId == null) {
            conversationMessageLabel.setText("Could not determine recipient user ID.");
            return;
        }

        Thread thread = new Thread(() -> {
            try {
                ConversationSummary conversation;

                try {
                    conversation = apiClient.getConversationBetweenUsers(
                            loggedInClientUser.getUserId(),
                            recipientUserId
                    );
                } catch (Exception notFoundException) {
                    conversation = apiClient.createConversation(
                            loggedInClientUser.getUserId(),
                            recipientUserId
                    );
                }

                if (attachments.isEmpty()) {
                    apiClient.sendMessage(
                            conversation.getConversationId(),
                            loggedInClientUser.getUserId(),
                            messageText
                    );
                } else {
                    apiClient.sendMessageWithAttachments(
                            conversation.getConversationId(),
                            messageText,
                            attachments
                    );
                }

                List<ConversationSummary> updatedConversations =
                        apiClient.getConversationsForUser(loggedInClientUser.getUserId());

                List<MessageSummary> updatedMessages =
                        apiClient.getMessages(conversation.getConversationId());

                Platform.runLater(() -> {
                    messageArea.clear();
                    selectedAttachmentPaths.getItems().clear();
                    conversationMessageLabel.setText("Message sent.");
                    conversationsList.setItems(FXCollections.observableArrayList(updatedConversations));
                    messagesList.setItems(FXCollections.observableArrayList(updatedMessages));
                });

            } catch (Exception exception) {
                Platform.runLater(() -> conversationMessageLabel.setText(exception.getMessage()));
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private Long getRecipientUserId(Object recipient) {
        if (recipient instanceof EmployeeSummary employee) {
            return employee.getUserId();
        }

        if (recipient instanceof ClientUserSummary clientUser) {
            return clientUser.getUserId();
        }

        if (recipient instanceof AgencyAdminSummary agencyAdmin) {
            return agencyAdmin.getUserId();
        }

        return null;
    }

    private <T> void configureStableComboBox(ComboBox<T> comboBox) {
        comboBox.setMinWidth(0);
        comboBox.setPrefWidth(COMBO_BOX_WIDTH);
        comboBox.setMaxWidth(COMBO_BOX_WIDTH);
        comboBox.setVisibleRowCount(8);
        comboBox.getStyleClass().add("stable-combo-box");
        comboBox.setButtonCell(createTruncatingComboCell());
        comboBox.setCellFactory(listView -> createTruncatingComboCell());
    }

    private <T> ListCell<T> createTruncatingComboCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item.toString());
                    String profilePictureUrl = ProfilePictureViewFactory.profilePictureUrlOf(item);
                    setGraphic(profilePictureUrl == null || profilePictureUrl.isBlank()
                            ? null
                            : ProfilePictureViewFactory.avatar(profilePictureUrl, 28));
                }
                setTextOverrun(OverrunStyle.ELLIPSIS);
                setMaxWidth(COMBO_BOX_WIDTH - 24);
            }
        };
    }

    public Parent getView() {
        return root;
    }
}
