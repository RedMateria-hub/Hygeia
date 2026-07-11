package org.example.hygeiafrontend.views;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import org.example.hygeiafrontend.api.apiClients.EmployeeDashboardApiClient;
import org.example.hygeiafrontend.models.*;
import org.example.hygeiafrontend.views.components.ConversationMessageCellFactory;
import org.example.hygeiafrontend.views.components.ProfilePictureViewFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDashboardView {

    private static final double COMBO_BOX_WIDTH = 340;

    private final BorderPane root;

    private final LoginResponse loggedInEmployee;
    private final EmployeeDashboardApiClient apiClient;
    private String currentProfilePictureUrl;
    private final StackPane headerAvatarContainer = new StackPane();
    private final HBox selectedRecipientProfileBox = new HBox(8);

    private final ListView<AgencySummary> agenciesList = new ListView<>();
    private final ListView<ClientSummary> clientsList = new ListView<>();
    private final ListView<ShiftSummary> shiftsList = new ListView<>();
    private final ListView<ContractSummary> contractsList = new ListView<>();

    private final ListView<ConversationSummary> conversationsList = new ListView<>();
    private final ListView<MessageSummary> messagesList = new ListView<>();

    private final ComboBox<Object> recipientComboBox = new ComboBox<>();
    private final TextArea messageArea = new TextArea();
    private final Label messageLabel = new Label();
    private final ListView<Path> selectedAttachmentPaths = new ListView<>();

    public EmployeeDashboardView(LoginResponse loggedInEmployee, Runnable onLogout) {
        this.loggedInEmployee = loggedInEmployee;
        this.apiClient = new EmployeeDashboardApiClient(loggedInEmployee.getAuthorizationHeader());
        this.currentProfilePictureUrl = loggedInEmployee.getProfilePictureUrl();

        root = new BorderPane();
        root.getStyleClass().add("home-root");

        root.setTop(createHeader(onLogout));
        root.setCenter(createContent());

        configureConversationSelection();
        configureMessageCellFactory();
        loadDashboardData();
    }

    private Parent createHeader(Runnable onLogout) {
        Label title = new Label("Welcome, " + loggedInEmployee.getFullName());
        title.getStyleClass().add("form-title");

        Label subtitle = new Label("Employee Dashboard");
        subtitle.getStyleClass().add("app-subtitle");

        VBox titleBox = new VBox(4, title, subtitle);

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

        Tab contractsTab = new Tab("Contracts");
        contractsTab.setClosable(false);
        contractsTab.setContent(createContractsTab());

        Tab conversationsTab = new Tab("Conversations");
        conversationsTab.setClosable(false);
        conversationsTab.setContent(createConversationsTab());

        tabPane.getTabs().addAll(overviewTab, contractsTab, conversationsTab);

        return tabPane;
    }

    private Parent createOverviewTab() {
        VBox agenciesBox = new VBox(12);
        agenciesBox.setPadding(new Insets(24));
        agenciesBox.getStyleClass().add("dashboard-card");

        Label agenciesTitle = new Label("Your Agencies");
        agenciesTitle.getStyleClass().add("section-label");

        agenciesList.setPrefHeight(260);
        agenciesBox.getChildren().addAll(agenciesTitle, agenciesList);

        VBox clientsBox = new VBox(12);
        clientsBox.setPadding(new Insets(24));
        clientsBox.getStyleClass().add("dashboard-card");

        Label clientsTitle = new Label("Your Clients");
        clientsTitle.getStyleClass().add("section-label");

        clientsList.setPrefHeight(260);
        clientsBox.getChildren().addAll(clientsTitle, clientsList);

        VBox shiftsBox = new VBox(12);
        shiftsBox.setPadding(new Insets(24));
        shiftsBox.getStyleClass().add("dashboard-card");

        Label shiftsTitle = new Label("Your Shifts");
        shiftsTitle.getStyleClass().add("section-label");

        shiftsList.setPrefHeight(260);
        shiftsBox.getChildren().addAll(shiftsTitle, shiftsList);

        HBox content = new HBox(24, agenciesBox, clientsBox, shiftsBox);
        content.setPadding(new Insets(24));

        HBox.setHgrow(agenciesBox, Priority.ALWAYS);
        HBox.setHgrow(clientsBox, Priority.ALWAYS);
        HBox.setHgrow(shiftsBox, Priority.ALWAYS);

        return content;
    }


    private Parent createContractsTab() {
        VBox contractsBox = new VBox(12);
        contractsBox.setPadding(new Insets(24));
        contractsBox.getStyleClass().add("dashboard-card");

        Label contractsTitle = new Label("Contracts Associated With You");
        contractsTitle.getStyleClass().add("section-label");

        Label helper = new Label("These are the agency-client contracts where you are selected as the employee.");
        helper.getStyleClass().add("app-subtitle");
        helper.setWrapText(true);

        contractsList.setPrefHeight(500);
        contractsList.setPlaceholder(new Label("No contracts are associated with you yet."));

        Button refreshButton = new Button("Refresh Contracts");
        refreshButton.getStyleClass().add("secondary-button");
        refreshButton.setOnAction(event -> refreshContracts());

        contractsBox.getChildren().addAll(contractsTitle, helper, refreshButton, contractsList);
        VBox.setVgrow(contractsList, Priority.ALWAYS);

        StackPane wrapper = new StackPane(contractsBox);
        wrapper.setPadding(new Insets(24));
        return wrapper;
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

        messageLabel.getStyleClass().add("error-label");
        messageLabel.setWrapText(true);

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
                messageLabel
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
                    messageLabel.setText("Profile picture updated.");
                    loadDashboardData();
                });
            } catch (Exception exception) {
                Platform.runLater(() -> messageLabel.setText(exception.getMessage()));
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
                    messageLabel.setText("Profile picture removed.");
                    loadDashboardData();
                });
            } catch (Exception exception) {
                Platform.runLater(() -> messageLabel.setText(exception.getMessage()));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void configureMessageCellFactory() {
        messagesList.setCellFactory(list -> ConversationMessageCellFactory.create(
                loggedInEmployee.getUserId(),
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
                messageLabel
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
                Long employeeId = loggedInEmployee.getUserId();

                List<AgencySummary> agencies = apiClient.getEmployeeAgencies(employeeId);
                List<ClientSummary> clients = apiClient.getEmployeeClients(employeeId);
                List<ShiftSummary> shifts = apiClient.getEmployeeShifts(employeeId);
                List<ContractSummary> contracts = apiClient.getEmployeeContracts();

                List<AgencyAdminSummary> agencyAdmins =
                        apiClient.getAgencyAdminsForEmployee(employeeId);

                List<ClientUserSummary> clientUsers =
                        apiClient.getClientUsersForEmployee(employeeId);

                List<ConversationSummary> conversations =
                        apiClient.getConversationsForUser(employeeId);

                List<Object> recipients = new ArrayList<>();
                recipients.addAll(agencyAdmins);
                recipients.addAll(clientUsers);

                Platform.runLater(() -> {
                    agenciesList.setItems(FXCollections.observableArrayList(agencies));
                    clientsList.setItems(FXCollections.observableArrayList(clients));
                    shiftsList.setItems(FXCollections.observableArrayList(shifts));
                    contractsList.setItems(FXCollections.observableArrayList(contracts));
                    conversationsList.setItems(FXCollections.observableArrayList(conversations));
                    recipientComboBox.setItems(FXCollections.observableArrayList(recipients));
                });

            } catch (Exception exception) {
                Platform.runLater(() -> messageLabel.setText(exception.getMessage()));
            }
        });

        thread.setDaemon(true);
        thread.start();
    }


    private void refreshContracts() {
        Thread thread = new Thread(() -> {
            try {
                List<ContractSummary> contracts = apiClient.getEmployeeContracts();

                Platform.runLater(() -> {
                    contractsList.setItems(FXCollections.observableArrayList(contracts));
                    messageLabel.setText("Contracts refreshed.");
                });
            } catch (Exception exception) {
                Platform.runLater(() -> messageLabel.setText(exception.getMessage()));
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
                Platform.runLater(() -> messageLabel.setText(exception.getMessage()));
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private void sendMessage() {
        Object selectedRecipient = recipientComboBox.getValue();

        if (selectedRecipient == null) {
            messageLabel.setText("Please choose a recipient.");
            return;
        }

        String messageText = messageArea.getText().trim();
        List<Path> attachments = new ArrayList<>(selectedAttachmentPaths.getItems());

        if (messageText.isEmpty() && attachments.isEmpty()) {
            messageLabel.setText("Message must contain text, files, or images.");
            return;
        }

        Long recipientUserId = getRecipientUserId(selectedRecipient);

        if (recipientUserId == null) {
            messageLabel.setText("Could not determine recipient user ID.");
            return;
        }

        Thread thread = new Thread(() -> {
            try {
                ConversationSummary conversation;

                try {
                    conversation = apiClient.getConversationBetweenUsers(
                            loggedInEmployee.getUserId(),
                            recipientUserId
                    );
                } catch (Exception notFoundException) {
                    conversation = apiClient.createConversation(
                            loggedInEmployee.getUserId(),
                            recipientUserId
                    );
                }

                if (attachments.isEmpty()) {
                    apiClient.sendMessage(
                            conversation.getConversationId(),
                            loggedInEmployee.getUserId(),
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
                        apiClient.getConversationsForUser(loggedInEmployee.getUserId());

                List<MessageSummary> updatedMessages =
                        apiClient.getMessages(conversation.getConversationId());

                Platform.runLater(() -> {
                    messageArea.clear();
                    selectedAttachmentPaths.getItems().clear();
                    messageLabel.setText("Message sent.");
                    conversationsList.setItems(FXCollections.observableArrayList(updatedConversations));
                    messagesList.setItems(FXCollections.observableArrayList(updatedMessages));
                });

            } catch (Exception exception) {
                Platform.runLater(() -> messageLabel.setText(exception.getMessage()));
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private Long getRecipientUserId(Object recipient) {
        if (recipient instanceof AgencyAdminSummary agencyAdmin) {
            return agencyAdmin.getUserId();
        }

        if (recipient instanceof ClientUserSummary clientUser) {
            return clientUser.getUserId();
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