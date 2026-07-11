package org.example.hygeiafrontend.views;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import org.example.hygeiafrontend.api.apiClients.AgencyDashboardApiClient;
import org.example.hygeiafrontend.api.requests.AgencyAdminCreateRequest;
import org.example.hygeiafrontend.api.requests.ContractCreateRequest;
import org.example.hygeiafrontend.models.*;
import org.example.hygeiafrontend.views.components.ConversationMessageCellFactory;
import org.example.hygeiafrontend.views.components.ProfilePictureViewFactory;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AgencyAdminDashboardView {

    private static final List<String> ALL_PERMISSIONS = Arrays.asList(
            "VIEW_AGENCY", "UPDATE_AGENCY",
            "VIEW_CLIENTS", "ADD_CLIENTS", "UPDATE_CLIENTS", "REMOVE_CLIENTS",
            "VIEW_EMPLOYEES", "ADD_EMPLOYEES", "UPDATE_EMPLOYEES", "REMOVE_EMPLOYEES",
            "VIEW_SHIFTS", "CREATE_SHIFTS", "UPDATE_SHIFTS", "DELETE_SHIFTS",
            "VIEW_CONVERSATIONS", "SEND_MESSAGES",
            "MANAGE_ADMINS", "MANAGE_ROLES"
    );

    private static final double SIDE_CARD_WIDTH = 390;
    private static final double COMBO_BOX_WIDTH = 340;

    private final BorderPane root;
    private final LoginResponse loggedInAdmin;
    private final AgencyDashboardApiClient apiClient;
    private String currentProfilePictureUrl;
    private final StackPane headerAvatarContainer = new StackPane();
    private final HBox selectedRecipientProfileBox = new HBox(8);

    private final Label messageLabel = new Label();

    private final ListView<EmployeeSummary> employeesList = new ListView<>();
    private final ListView<ClientSummary> clientsList = new ListView<>();

    private final TextField employeeSearchField = new TextField();
    private final ListView<EmployeeSummary> employeeSearchResultsList = new ListView<>();

    private final TextField clientSearchField = new TextField();
    private final ListView<ClientSummary> clientSearchResultsList = new ListView<>();

    private final ListView<ShiftSummary> pendingShiftsList = new ListView<>();
    private final ComboBox<EmployeeSummary> shiftEmployeeComboBox = new ComboBox<>();

    private final ListView<ContractSummary> contractsList = new ListView<>();
    private final ComboBox<ClientSummary> contractClientComboBox = new ComboBox<>();
    private final ComboBox<EmployeeSummary> contractEmployeeComboBox = new ComboBox<>();
    private final TextField contractPercentageField = new TextField();
    private final TextField contractStartDateField = new TextField();
    private final TextField contractEndDateField = new TextField();

    private final ListView<ConversationSummary> conversationsList = new ListView<>();
    private final ListView<MessageSummary> messagesList = new ListView<>();
    private final ComboBox<Object> recipientComboBox = new ComboBox<>();
    private final TextArea messageArea = new TextArea();
    private final ListView<Path> selectedAttachmentPaths = new ListView<>();

    private final ListView<RoleSummary> rolesList = new ListView<>();
    private final TextField roleNameField = new TextField();
    private final VBox permissionsBox = new VBox(8);
    private final List<CheckBox> permissionCheckBoxes = new ArrayList<>();

    private final ListView<AgencyAdminSummary> adminsList = new ListView<>();
    private final TextField adminFirstNameField = new TextField();
    private final TextField adminLastNameField = new TextField();
    private final PasswordField adminPasswordField = new PasswordField();
    private final TextField adminEmailField = new TextField();
    private final TextField adminPhoneField = new TextField();
    private final TextField adminBirthDateField = new TextField();
    private final ComboBox<String> adminGenderComboBox = new ComboBox<>();
    private final ComboBox<RoleSummary> adminRoleComboBox = new ComboBox<>();
    private final ComboBox<RoleSummary> assignRoleComboBox = new ComboBox<>();

    public AgencyAdminDashboardView(LoginResponse loggedInAdmin, Runnable onLogout) {
        this.loggedInAdmin = loggedInAdmin;
        this.apiClient = new AgencyDashboardApiClient(loggedInAdmin.getAuthorizationHeader());
        this.currentProfilePictureUrl = loggedInAdmin.getProfilePictureUrl();

        root = new BorderPane();
        root.getStyleClass().add("home-root");
        messageLabel.getStyleClass().add("error-label");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);

        root.setTop(createHeader(onLogout));
        root.setCenter(createContent());

        configureConversationSelection();
        configureMessageCellFactory();
        loadDashboardData();
    }

    private Parent createHeader(Runnable onLogout) {
        Label title = new Label("Welcome, " + loggedInAdmin.getFullName());
        title.getStyleClass().add("form-title");

        String roleName = loggedInAdmin.getAgencyAdminRoleName() == null
                ? "No agency role assigned"
                : loggedInAdmin.getAgencyAdminRoleName();
        String agencyName = loggedInAdmin.getAgencyName().isBlank() ? "" : " - " + loggedInAdmin.getAgencyName();
        Label agencyLabel = new Label("Agency ID: " + loggedInAdmin.getAgencyId() + agencyName + " • Role: " + roleName);
        agencyLabel.getStyleClass().add("app-subtitle");

        VBox titleBox = new VBox(4, title, agencyLabel, messageLabel);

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
        tabPane.getTabs().add(tab("Overview", createOverviewTab()));

        if (canAny("ADD_CLIENTS", "REMOVE_CLIENTS", "ADD_EMPLOYEES", "REMOVE_EMPLOYEES")) {
            tabPane.getTabs().add(tab("Manage Agency", createManagementTab()));
        }

        if (canAny("VIEW_SHIFTS", "UPDATE_SHIFTS")) {
            tabPane.getTabs().add(tab("Shifts", createShiftAssignmentTab()));
        }

        if (canAny("VIEW_AGENCY", "UPDATE_AGENCY", "VIEW_CLIENTS", "VIEW_EMPLOYEES")) {
            tabPane.getTabs().add(tab("Contracts", createContractsTab()));
        }

        if (canAny("VIEW_CONVERSATIONS", "SEND_MESSAGES")) {
            tabPane.getTabs().add(tab("Conversations", createConversationsTab()));
        }

        if (can("MANAGE_ROLES")) {
            tabPane.getTabs().add(tab("Roles", createRolesTab()));
        }

        if (can("MANAGE_ADMINS")) {
            tabPane.getTabs().add(tab("Agency Admins", createAdminsTab()));
        }

        return tabPane;
    }

    private Tab tab(String title, Parent content) {
        Tab tab = new Tab(title);
        tab.setClosable(false);
        tab.setContent(content);
        return tab;
    }

    private Parent createOverviewTab() {
        HBox content = new HBox(24);
        content.setPadding(new Insets(24));

        if (can("VIEW_EMPLOYEES")) {
            VBox employeesBox = card("Agency Employees");
            employeesList.setPrefHeight(320);
            employeesBox.getChildren().add(employeesList);
            content.getChildren().add(employeesBox);
            HBox.setHgrow(employeesBox, Priority.ALWAYS);
        }

        if (can("VIEW_CLIENTS")) {
            VBox clientsBox = card("Agency Clients");
            clientsList.setPrefHeight(320);
            clientsBox.getChildren().add(clientsList);
            content.getChildren().add(clientsBox);
            HBox.setHgrow(clientsBox, Priority.ALWAYS);
        }

        if (content.getChildren().isEmpty()) {
            content.getChildren().add(noPermissionBox("You do not have permission to view agency clients or employees."));
        }

        return content;
    }

    private Parent createManagementTab() {
        HBox content = new HBox(24);
        content.setPadding(new Insets(24));

        if (canAny("ADD_EMPLOYEES", "REMOVE_EMPLOYEES")) {
            VBox employeeBox = card("Manage Agency Employees");
            employeeSearchField.setPromptText("Search employees by first name, last name, or email");
            employeeSearchField.getStyleClass().add("form-field");

            Button searchEmployeesButton = new Button("Search Employees");
            searchEmployeesButton.getStyleClass().add("secondary-button");
            searchEmployeesButton.setDisable(!can("ADD_EMPLOYEES"));
            searchEmployeesButton.setOnAction(event -> searchEmployees());

            Button addEmployeeButton = new Button("Add Selected Employee");
            addEmployeeButton.getStyleClass().add("primary-button");
            addEmployeeButton.setDisable(!can("ADD_EMPLOYEES"));
            addEmployeeButton.setOnAction(event -> addSelectedEmployeeToAgency());

            Button removeEmployeeButton = new Button("Remove Selected Current Employee");
            removeEmployeeButton.getStyleClass().add("secondary-button");
            removeEmployeeButton.setDisable(!can("REMOVE_EMPLOYEES"));
            removeEmployeeButton.setOnAction(event -> removeSelectedEmployeeFromAgency());

            employeeSearchResultsList.setPrefHeight(220);
            employeeBox.getChildren().addAll(employeeSearchField, new HBox(12, searchEmployeesButton, addEmployeeButton), employeeSearchResultsList, removeEmployeeButton);
            content.getChildren().add(employeeBox);
            HBox.setHgrow(employeeBox, Priority.ALWAYS);
        }

        if (canAny("ADD_CLIENTS", "REMOVE_CLIENTS")) {
            VBox clientBox = card("Manage Agency Clients");
            clientSearchField.setPromptText("Search clients by name");
            clientSearchField.getStyleClass().add("form-field");

            Button searchClientsButton = new Button("Search Clients");
            searchClientsButton.getStyleClass().add("secondary-button");
            searchClientsButton.setDisable(!can("ADD_CLIENTS"));
            searchClientsButton.setOnAction(event -> searchClients());

            Button addClientButton = new Button("Add Selected Client");
            addClientButton.getStyleClass().add("primary-button");
            addClientButton.setDisable(!can("ADD_CLIENTS"));
            addClientButton.setOnAction(event -> addSelectedClientToAgency());

            Button removeClientButton = new Button("Remove Selected Current Client");
            removeClientButton.getStyleClass().add("secondary-button");
            removeClientButton.setDisable(!can("REMOVE_CLIENTS"));
            removeClientButton.setOnAction(event -> removeSelectedClientFromAgency());

            clientSearchResultsList.setPrefHeight(220);
            clientBox.getChildren().addAll(clientSearchField, new HBox(12, searchClientsButton, addClientButton), clientSearchResultsList, removeClientButton);
            content.getChildren().add(clientBox);
            HBox.setHgrow(clientBox, Priority.ALWAYS);
        }

        return content;
    }

    private Parent createShiftAssignmentTab() {
        HBox content = new HBox(24);
        content.setPadding(new Insets(24));

        VBox shiftsBox = card("Pending Client Shifts");
        pendingShiftsList.setPrefHeight(430);
        shiftsBox.getChildren().add(pendingShiftsList);

        VBox assignBox = card("Assign Agency Employee");
        configureFixedWidthCard(assignBox);
        shiftEmployeeComboBox.setPromptText("Choose employee from this agency");
        configureStableComboBox(shiftEmployeeComboBox);

        Button assignButton = new Button("Assign Employee to Selected Shift");
        assignButton.getStyleClass().add("primary-button");
        assignButton.setDisable(!can("UPDATE_SHIFTS"));
        assignButton.setOnAction(event -> assignEmployeeToSelectedShift());

        Button refreshButton = new Button("Refresh Pending Shifts");
        refreshButton.getStyleClass().add("secondary-button");
        refreshButton.setDisable(!can("VIEW_SHIFTS"));
        refreshButton.setOnAction(event -> refreshPendingShifts());

        Label helper = new Label("Only pending shifts without an assigned employee are shown here.");
        helper.getStyleClass().add("helper-text");
        helper.setWrapText(true);

        assignBox.getChildren().addAll(shiftEmployeeComboBox, assignButton, refreshButton, helper);
        content.getChildren().addAll(shiftsBox, assignBox);
        HBox.setHgrow(shiftsBox, Priority.ALWAYS);
        HBox.setHgrow(assignBox, Priority.NEVER);
        return content;
    }

    private Parent createContractsTab() {
        HBox content = new HBox(24);
        content.setPadding(new Insets(24));

        VBox contractsBox = card("Agency Contracts");
        contractsList.setPrefHeight(430);
        contractsList.setPlaceholder(new Label("No contracts yet."));
        Button refreshButton = new Button("Refresh Contracts");
        refreshButton.getStyleClass().add("secondary-button");
        refreshButton.setOnAction(event -> refreshContracts());
        contractsBox.getChildren().addAll(contractsList, refreshButton);

        VBox createBox = card("Create Contract");
        configureFixedWidthCard(createBox);
        contractClientComboBox.setPromptText("Choose client associated with this agency");
        configureStableComboBox(contractClientComboBox);
        contractEmployeeComboBox.setPromptText("Choose employee associated with this agency");
        configureStableComboBox(contractEmployeeComboBox);
        contractPercentageField.setPromptText("Agency percentage, e.g. 15");
        contractStartDateField.setPromptText("Start date: yyyy-MM-dd");
        contractEndDateField.setPromptText("End date: yyyy-MM-dd, optional");
        contractPercentageField.getStyleClass().add("form-field");
        contractStartDateField.getStyleClass().add("form-field");
        contractEndDateField.getStyleClass().add("form-field");

        Button createButton = new Button("Create Contract");
        createButton.getStyleClass().add("primary-button");
        createButton.setDisable(!can("UPDATE_AGENCY"));
        createButton.setOnAction(event -> createContract());

        Label helper = new Label("Contracts can only be created for clients and employees already associated with your agency.");
        helper.getStyleClass().add("helper-text");
        helper.setWrapText(true);
        createBox.getChildren().addAll(contractClientComboBox, contractEmployeeComboBox, contractPercentageField,
                contractStartDateField, contractEndDateField, createButton, helper);

        content.getChildren().addAll(contractsBox, createBox);
        HBox.setHgrow(contractsBox, Priority.ALWAYS);
        HBox.setHgrow(createBox, Priority.NEVER);
        return content;
    }

    private Parent createConversationsTab() {
        conversationsList.setPrefWidth(300);
        conversationsList.setPlaceholder(new Label("No conversations yet."));
        VBox conversationsBox = card("Conversations");
        conversationsBox.setPrefWidth(330);
        conversationsBox.getChildren().add(conversationsList);
        VBox.setVgrow(conversationsList, Priority.ALWAYS);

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
        attachButton.setDisable(!can("SEND_MESSAGES"));
        attachButton.setOnAction(event -> chooseAttachments());

        Button clearAttachmentsButton = new Button("Clear attachments");
        clearAttachmentsButton.getStyleClass().add("secondary-button");
        clearAttachmentsButton.setOnAction(event -> selectedAttachmentPaths.getItems().clear());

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
        sendButton.setDisable(!can("SEND_MESSAGES"));
        sendButton.setOnAction(event -> sendMessage());

        selectedRecipientProfileBox.setAlignment(Pos.CENTER_LEFT);
        updateSelectedRecipientProfile(null);

        VBox composerBox = new VBox(10, recipientComboBox, selectedRecipientProfileBox, messageArea,
                new HBox(10, attachButton, clearAttachmentsButton), selectedAttachmentPaths, sendButton);
        composerBox.setPadding(new Insets(14));
        composerBox.getStyleClass().add("composer-box");
        composerBox.setFillWidth(false);
        composerBox.setDisable(!can("SEND_MESSAGES"));

        VBox chatBox = card("Messages");
        chatBox.getChildren().addAll(messagesList, composerBox);
        VBox.setVgrow(messagesList, Priority.ALWAYS);

        HBox content = new HBox(20, conversationsBox, chatBox);
        content.setPadding(new Insets(24));
        HBox.setHgrow(chatBox, Priority.ALWAYS);
        return content;
    }

    private Parent createRolesTab() {
        HBox content = new HBox(24);
        content.setPadding(new Insets(24));

        VBox listBox = card("Agency Roles");
        rolesList.setPrefHeight(460);
        rolesList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(RoleSummary item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item + "\n" + item.getPermissionsText());
            }
        });
        Button refreshButton = new Button("Refresh Roles");
        refreshButton.getStyleClass().add("secondary-button");
        refreshButton.setOnAction(event -> refreshRolesAndAdmins());
        Button deleteButton = new Button("Delete Selected Role");
        deleteButton.getStyleClass().add("secondary-button");
        deleteButton.setOnAction(event -> deleteSelectedRole());
        listBox.getChildren().addAll(rolesList, new HBox(10, refreshButton, deleteButton));

        VBox formBox = card("Create or Update Role");
        configureFixedWidthCard(formBox);
        roleNameField.setPromptText("Role name");
        roleNameField.getStyleClass().add("form-field");
        permissionsBox.getChildren().clear();
        permissionCheckBoxes.clear();
        for (String permission : ALL_PERMISSIONS) {
            CheckBox checkBox = new CheckBox(permission);
            permissionCheckBoxes.add(checkBox);
            permissionsBox.getChildren().add(checkBox);
        }
        rolesList.getSelectionModel().selectedItemProperty().addListener((observable, oldRole, selectedRole) -> fillRoleForm(selectedRole));

        Button checkAllPermissionsButton = new Button("Check All Permissions");
        checkAllPermissionsButton.getStyleClass().add("secondary-button");
        checkAllPermissionsButton.setOnAction(event -> setAllPermissionsSelected(true));

        Button uncheckAllPermissionsButton = new Button("Uncheck All Permissions");
        uncheckAllPermissionsButton.getStyleClass().add("secondary-button");
        uncheckAllPermissionsButton.setOnAction(event -> setAllPermissionsSelected(false));

        HBox permissionButtons = new HBox(10, checkAllPermissionsButton, uncheckAllPermissionsButton);
        permissionButtons.setAlignment(Pos.CENTER_LEFT);

        Button createRoleButton = new Button("Create Role");
        createRoleButton.getStyleClass().add("primary-button");
        createRoleButton.setOnAction(event -> createRole());
        Button updateRoleButton = new Button("Update Selected Role");
        updateRoleButton.getStyleClass().add("secondary-button");
        updateRoleButton.setOnAction(event -> updateSelectedRole());

        ScrollPane permissionsScroll = new ScrollPane(permissionsBox);
        permissionsScroll.setFitToWidth(true);
        permissionsScroll.setPrefHeight(320);
        formBox.getChildren().addAll(roleNameField, permissionButtons, permissionsScroll, new HBox(10, createRoleButton, updateRoleButton));

        content.getChildren().addAll(listBox, formBox);
        HBox.setHgrow(listBox, Priority.ALWAYS);
        HBox.setHgrow(formBox, Priority.NEVER);
        return content;
    }

    private Parent createAdminsTab() {
        HBox content = new HBox(24);
        content.setPadding(new Insets(24));

        VBox listBox = card("Agency Admins");
        adminsList.setPrefHeight(400);
        assignRoleComboBox.setPromptText("Choose new role for selected admin");
        configureStableComboBox(assignRoleComboBox);
        Button assignRoleButton = new Button("Assign Role to Selected Admin");
        assignRoleButton.getStyleClass().add("secondary-button");
        assignRoleButton.setOnAction(event -> assignRoleToSelectedAdmin());
        Button deleteAdminButton = new Button("Delete Selected Admin");
        deleteAdminButton.getStyleClass().add("secondary-button");
        deleteAdminButton.setOnAction(event -> deleteSelectedAdmin());
        Button refreshButton = new Button("Refresh Admins/Roles");
        refreshButton.getStyleClass().add("secondary-button");
        refreshButton.setOnAction(event -> refreshRolesAndAdmins());
        listBox.getChildren().addAll(adminsList, assignRoleComboBox, assignRoleButton, new HBox(10, refreshButton, deleteAdminButton));

        VBox formBox = card("Create Agency Admin");
        configureFixedWidthCard(formBox);
        adminFirstNameField.setPromptText("First name");
        adminLastNameField.setPromptText("Last name");
        adminPasswordField.setPromptText("Password");
        adminEmailField.setPromptText("Email");
        adminPhoneField.setPromptText("Phone number");
        adminBirthDateField.setPromptText("Birth date: yyyy-MM-dd");
        adminGenderComboBox.setItems(FXCollections.observableArrayList("MALE", "FEMALE", "OTHER"));
        adminGenderComboBox.setPromptText("Gender");
        adminRoleComboBox.setPromptText("Role for this admin");
        configureStableComboBox(adminRoleComboBox);
        for (TextField field : List.of(adminFirstNameField, adminLastNameField, adminEmailField, adminPhoneField, adminBirthDateField)) {
            field.getStyleClass().add("form-field");
        }
        adminPasswordField.getStyleClass().add("form-field");

        Button createAdminButton = new Button("Create Agency Admin");
        createAdminButton.getStyleClass().add("primary-button");
        createAdminButton.setOnAction(event -> createAgencyAdmin());
        formBox.getChildren().addAll(adminFirstNameField, adminLastNameField, adminPasswordField, adminEmailField,
                adminPhoneField, adminBirthDateField, adminGenderComboBox, adminRoleComboBox, createAdminButton);

        content.getChildren().addAll(listBox, formBox);
        HBox.setHgrow(listBox, Priority.ALWAYS);
        HBox.setHgrow(formBox, Priority.NEVER);
        return content;
    }

    private void configureFixedWidthCard(Region region) {
        region.setMinWidth(SIDE_CARD_WIDTH);
        region.setPrefWidth(SIDE_CARD_WIDTH);
        region.setMaxWidth(SIDE_CARD_WIDTH);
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

    private VBox card(String titleText) {
        VBox box = new VBox(12);
        box.setPadding(new Insets(24));
        box.getStyleClass().add("dashboard-card");
        Label title = new Label(titleText);
        title.getStyleClass().add("section-label");
        box.getChildren().add(title);
        return box;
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

    private Parent noPermissionBox(String text) {
        VBox box = card("Permission needed");
        Label label = new Label(text);
        label.getStyleClass().add("helper-text");
        label.setWrapText(true);
        box.getChildren().add(label);
        return box;
    }

    private boolean can(String permission) {
        return loggedInAdmin.hasPermission(permission);
    }

    private boolean canAny(String... permissions) {
        return loggedInAdmin.hasAnyPermission(permissions);
    }

    private void configureConversationSelection() {
        conversationsList.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selectedConversation) -> {
            if (selectedConversation != null && can("VIEW_CONVERSATIONS")) {
                loadMessages(selectedConversation.getConversationId());
            }
        });

        recipientComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selectedRecipient) ->
                updateSelectedRecipientProfile(selectedRecipient)
        );
    }

    private void configureMessageCellFactory() {
        messagesList.setCellFactory(list -> ConversationMessageCellFactory.create(
                loggedInAdmin.getUserId(),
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

    private void loadDashboardData() {
        Thread thread = new Thread(() -> {
            try {
                List<EmployeeSummary> employees = can("VIEW_EMPLOYEES") || canAny("ADD_EMPLOYEES", "REMOVE_EMPLOYEES", "UPDATE_SHIFTS", "UPDATE_AGENCY")
                        ? apiClient.getAgencyEmployees(loggedInAdmin.getAgencyId()) : new ArrayList<>();
                List<ClientSummary> clients = can("VIEW_CLIENTS") || canAny("ADD_CLIENTS", "REMOVE_CLIENTS", "VIEW_SHIFTS", "UPDATE_AGENCY")
                        ? apiClient.getAgencyClients(loggedInAdmin.getAgencyId()) : new ArrayList<>();
                List<ShiftSummary> pendingShifts = can("VIEW_SHIFTS") && !clients.isEmpty() ? getPendingShiftsForClients(clients) : new ArrayList<>();
                List<ContractSummary> contracts = canAny("VIEW_AGENCY", "UPDATE_AGENCY") ? apiClient.getContracts() : new ArrayList<>();
                List<ConversationSummary> conversations = can("VIEW_CONVERSATIONS") ? apiClient.getConversationsForUser(loggedInAdmin.getUserId()) : new ArrayList<>();
                List<RoleSummary> roles = canAny("MANAGE_ROLES", "MANAGE_ADMINS") ? apiClient.getRoles() : new ArrayList<>();
                List<AgencyAdminSummary> admins = can("MANAGE_ADMINS") ? apiClient.getAgencyAdmins() : new ArrayList<>();
                List<AgencyAdminSummary> agencyAdminRecipients = canAny("VIEW_CONVERSATIONS", "SEND_MESSAGES")
                        ? apiClient.getAgencyAdminConversationRecipients() : new ArrayList<>();

                List<Object> recipients = new ArrayList<>();
                if (can("SEND_MESSAGES")) {
                    recipients.addAll(agencyAdminRecipients);
                    recipients.addAll(employees);
                    for (ClientSummary client : clients) {
                        recipients.addAll(apiClient.getClientUsers(client.getClientId()));
                    }
                }

                Platform.runLater(() -> {
                    employeesList.setItems(FXCollections.observableArrayList(employees));
                    clientsList.setItems(FXCollections.observableArrayList(clients));
                    pendingShiftsList.setItems(FXCollections.observableArrayList(pendingShifts));
                    shiftEmployeeComboBox.setItems(FXCollections.observableArrayList(employees));
                    contractsList.setItems(FXCollections.observableArrayList(contracts));
                    contractClientComboBox.setItems(FXCollections.observableArrayList(clients));
                    contractEmployeeComboBox.setItems(FXCollections.observableArrayList(employees));
                    conversationsList.setItems(FXCollections.observableArrayList(conversations));
                    recipientComboBox.setItems(FXCollections.observableArrayList(recipients));
                    rolesList.setItems(FXCollections.observableArrayList(roles));
                    adminRoleComboBox.setItems(FXCollections.observableArrayList(roles));
                    assignRoleComboBox.setItems(FXCollections.observableArrayList(roles));
                    adminsList.setItems(FXCollections.observableArrayList(admins));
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
                Platform.runLater(() -> messagesList.setItems(FXCollections.observableArrayList(messages)));
            } catch (Exception exception) {
                Platform.runLater(() -> messageLabel.setText(exception.getMessage()));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void searchEmployees() {
        if (!can("ADD_EMPLOYEES")) {
            messageLabel.setText("You need ADD_EMPLOYEES permission.");
            return;
        }
        String query = employeeSearchField.getText().trim();
        if (query.isEmpty()) {
            messageLabel.setText("Please enter a search value for employees.");
            return;
        }
        runAsync(() -> apiClient.searchEmployees(query), employees -> {
            employeeSearchResultsList.setItems(FXCollections.observableArrayList(employees));
            messageLabel.setText("");
        });
    }

    private void searchClients() {
        if (!can("ADD_CLIENTS")) {
            messageLabel.setText("You need ADD_CLIENTS permission.");
            return;
        }
        String query = clientSearchField.getText().trim();
        if (query.isEmpty()) {
            messageLabel.setText("Please enter a search value for clients.");
            return;
        }
        runAsync(() -> apiClient.searchClients(query), clients -> {
            clientSearchResultsList.setItems(FXCollections.observableArrayList(clients));
            messageLabel.setText("");
        });
    }

    private void addSelectedEmployeeToAgency() {
        EmployeeSummary selectedEmployee = employeeSearchResultsList.getSelectionModel().getSelectedItem();
        if (selectedEmployee == null) {
            messageLabel.setText("Please select an employee first.");
            return;
        }
        messageLabel.setText("Adding employee to agency...");
        runAsync(() -> {
            apiClient.addEmployeeToAgency(loggedInAdmin.getAgencyId(), selectedEmployee.getUserId());
            return apiClient.getAgencyEmployees(loggedInAdmin.getAgencyId());
        }, employees -> {
            employeesList.setItems(FXCollections.observableArrayList(employees));
            shiftEmployeeComboBox.setItems(FXCollections.observableArrayList(employees));
            contractEmployeeComboBox.setItems(FXCollections.observableArrayList(employees));
            messageLabel.setText("Employee added to agency.");
            loadDashboardData();
        });
    }

    private void addSelectedClientToAgency() {
        ClientSummary selectedClient = clientSearchResultsList.getSelectionModel().getSelectedItem();
        if (selectedClient == null) {
            messageLabel.setText("Please select a client first.");
            return;
        }
        messageLabel.setText("Adding client to agency...");
        runAsync(() -> {
            apiClient.addClientToAgency(loggedInAdmin.getAgencyId(), selectedClient.getClientId());
            return apiClient.getAgencyClients(loggedInAdmin.getAgencyId());
        }, clients -> {
            clientsList.setItems(FXCollections.observableArrayList(clients));
            contractClientComboBox.setItems(FXCollections.observableArrayList(clients));
            messageLabel.setText("Client added to agency.");
            loadDashboardData();
        });
    }

    private void removeSelectedEmployeeFromAgency() {
        EmployeeSummary selectedEmployee = employeesList.getSelectionModel().getSelectedItem();
        if (selectedEmployee == null) {
            messageLabel.setText("Select an employee from the Overview list first.");
            return;
        }
        runAsync(() -> {
            apiClient.removeEmployeeFromAgency(loggedInAdmin.getAgencyId(), selectedEmployee.getUserId());
            return apiClient.getAgencyEmployees(loggedInAdmin.getAgencyId());
        }, employees -> {
            employeesList.setItems(FXCollections.observableArrayList(employees));
            shiftEmployeeComboBox.setItems(FXCollections.observableArrayList(employees));
            contractEmployeeComboBox.setItems(FXCollections.observableArrayList(employees));
            messageLabel.setText("Employee removed from agency.");
        });
    }

    private void removeSelectedClientFromAgency() {
        ClientSummary selectedClient = clientsList.getSelectionModel().getSelectedItem();
        if (selectedClient == null) {
            messageLabel.setText("Select a client from the Overview list first.");
            return;
        }
        runAsync(() -> {
            apiClient.removeClientFromAgency(loggedInAdmin.getAgencyId(), selectedClient.getClientId());
            return apiClient.getAgencyClients(loggedInAdmin.getAgencyId());
        }, clients -> {
            clientsList.setItems(FXCollections.observableArrayList(clients));
            contractClientComboBox.setItems(FXCollections.observableArrayList(clients));
            messageLabel.setText("Client removed from agency.");
            loadDashboardData();
        });
    }

    private List<ShiftSummary> getPendingShiftsForClients(List<ClientSummary> clients) throws IOException, InterruptedException {
        // Use the agency-scoped shift endpoint instead of the old client-dashboard path.
        // Shifts no longer have contracts, so agency visibility must be based on the
        // shift client's agency association.
        List<ShiftSummary> pendingShifts = new ArrayList<>();
        for (ShiftSummary shift : apiClient.getAllShifts()) {
            if (shift.isPending() && shift.hasNoEmployeeAssigned()) {
                pendingShifts.add(shift);
            }
        }
        return pendingShifts;
    }

    private void refreshPendingShifts() {
        runAsync(() -> {
            List<ClientSummary> clients = apiClient.getAgencyClients(loggedInAdmin.getAgencyId());
            return getPendingShiftsForClients(clients);
        }, pendingShifts -> {
            pendingShiftsList.setItems(FXCollections.observableArrayList(pendingShifts));
            messageLabel.setText("Pending shifts refreshed.");
        });
    }

    private void assignEmployeeToSelectedShift() {
        ShiftSummary selectedShift = pendingShiftsList.getSelectionModel().getSelectedItem();
        EmployeeSummary selectedEmployee = shiftEmployeeComboBox.getValue();
        if (selectedShift == null || selectedEmployee == null) {
            messageLabel.setText("Please select both a pending shift and an agency employee.");
            return;
        }
        runAsync(() -> {
            apiClient.assignEmployeeToShift(selectedShift.getShiftId(), selectedEmployee.getUserId());
            List<ClientSummary> clients = apiClient.getAgencyClients(loggedInAdmin.getAgencyId());
            return getPendingShiftsForClients(clients);
        }, pendingShifts -> {
            pendingShiftsList.setItems(FXCollections.observableArrayList(pendingShifts));
            messageLabel.setText("Employee assigned to shift.");
        });
    }

    private void refreshContracts() {
        runAsync(apiClient::getContracts, contracts -> {
            contractsList.setItems(FXCollections.observableArrayList(contracts));
            messageLabel.setText("Contracts refreshed.");
        });
    }

    private void createContract() {
        ClientSummary selectedClient = contractClientComboBox.getValue();
        EmployeeSummary selectedEmployee = contractEmployeeComboBox.getValue();
        if (selectedClient == null || selectedEmployee == null) {
            messageLabel.setText("Please choose both a client and an employee from this agency.");
            return;
        }
        BigDecimal agencyPercentage;
        try {
            agencyPercentage = new BigDecimal(contractPercentageField.getText().trim());
        } catch (NumberFormatException exception) {
            messageLabel.setText("Agency percentage must be a number.");
            return;
        }
        if (agencyPercentage.compareTo(BigDecimal.ZERO) < 0 || agencyPercentage.compareTo(new BigDecimal("100")) > 0) {
            messageLabel.setText("Agency percentage must be between 0 and 100.");
            return;
        }
        String startDate = contractStartDateField.getText().trim();
        String endDate = contractEndDateField.getText().trim();
        if (!isValidDate(startDate) || (!endDate.isEmpty() && !isValidDate(endDate))) {
            messageLabel.setText("Dates must use yyyy-MM-dd format.");
            return;
        }
        if (!endDate.isEmpty() && LocalDate.parse(endDate).isBefore(LocalDate.parse(startDate))) {
            messageLabel.setText("End date cannot be before start date.");
            return;
        }
        ContractCreateRequest request = new ContractCreateRequest(loggedInAdmin.getAgencyId(), selectedClient.getClientId(),
                selectedEmployee.getUserId(), agencyPercentage, startDate, endDate.isEmpty() ? null : endDate);
        runAsync(() -> {
            apiClient.createContract(request);
            return apiClient.getContracts();
        }, contracts -> {
            contractsList.setItems(FXCollections.observableArrayList(contracts));
            contractPercentageField.clear();
            contractStartDateField.clear();
            contractEndDateField.clear();
            messageLabel.setText("Contract created.");
        });
    }

    private boolean isValidDate(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            LocalDate.parse(value);
            return true;
        } catch (DateTimeParseException exception) {
            return false;
        }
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
        if (selectedFiles != null) {
            for (File file : selectedFiles) {
                Path path = file.toPath();
                if (!selectedAttachmentPaths.getItems().contains(path)) {
                    selectedAttachmentPaths.getItems().add(path);
                }
            }
        }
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
        runAsync(() -> {
            ConversationSummary conversation;
            try {
                conversation = apiClient.createConversation(loggedInAdmin.getUserId(), recipientUserId);
            } catch (Exception duplicateOrExistingException) {
                List<ConversationSummary> conversations = apiClient.getConversationsForUser(loggedInAdmin.getUserId());
                conversation = conversations.stream()
                        .filter(c -> c.getUser1Id().equals(recipientUserId) || c.getUser2Id().equals(recipientUserId))
                        .findFirst()
                        .orElseThrow(() -> duplicateOrExistingException);
            }
            if (attachments.isEmpty()) {
                apiClient.sendMessage(conversation.getConversationId(), loggedInAdmin.getUserId(), messageText);
            } else {
                apiClient.sendMessageWithAttachments(conversation.getConversationId(), messageText, attachments);
            }
            List<MessageSummary> updatedMessages = apiClient.getMessages(conversation.getConversationId());
            List<ConversationSummary> updatedConversations = apiClient.getConversationsForUser(loggedInAdmin.getUserId());
            return List.of(updatedMessages, updatedConversations);
        }, result -> {
            messageArea.clear();
            selectedAttachmentPaths.getItems().clear();
            messagesList.setItems(FXCollections.observableArrayList((List<MessageSummary>) result.get(0)));
            conversationsList.setItems(FXCollections.observableArrayList((List<ConversationSummary>) result.get(1)));
            messageLabel.setText("Message sent.");
        });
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

    private void refreshAgencyAdminRecipientsInConversationDropdown(List<AgencyAdminSummary> adminRecipients) {
        List<Object> currentRecipients = new ArrayList<>(recipientComboBox.getItems());
        currentRecipients.removeIf(item -> item instanceof AgencyAdminSummary);
        currentRecipients.addAll(0, adminRecipients);
        recipientComboBox.setItems(FXCollections.observableArrayList(currentRecipients));
    }

    private void fillRoleForm(RoleSummary role) {
        if (role == null) {
            return;
        }
        roleNameField.setText(role.getName());
        for (CheckBox checkBox : permissionCheckBoxes) {
            checkBox.setSelected(role.getPermissions().contains(checkBox.getText()));
        }
    }

    private void setAllPermissionsSelected(boolean selected) {
        for (CheckBox checkBox : permissionCheckBoxes) {
            checkBox.setSelected(selected);
        }
    }

    private List<String> selectedPermissions() {
        List<String> selected = new ArrayList<>();
        for (CheckBox checkBox : permissionCheckBoxes) {
            if (checkBox.isSelected()) {
                selected.add(checkBox.getText());
            }
        }
        return selected;
    }

    private void createRole() {
        String name = roleNameField.getText().trim();
        List<String> permissions = selectedPermissions();
        if (name.isEmpty() || permissions.isEmpty()) {
            messageLabel.setText("Role name and at least one permission are required.");
            return;
        }
        runAsync(() -> {
            apiClient.createRole(name, loggedInAdmin.getAgencyId(), permissions);
            return apiClient.getRoles();
        }, roles -> {
            updateRoleLists(roles);
            roleNameField.clear();
            permissionCheckBoxes.forEach(checkBox -> checkBox.setSelected(false));
            messageLabel.setText("Role created.");
        });
    }

    private void updateSelectedRole() {
        RoleSummary selectedRole = rolesList.getSelectionModel().getSelectedItem();
        if (selectedRole == null) {
            messageLabel.setText("Please select a role first.");
            return;
        }
        if (selectedRole.isSystemRole()) {
            messageLabel.setText("System roles like Super Admin cannot be updated.");
            return;
        }
        String name = roleNameField.getText().trim();
        List<String> permissions = selectedPermissions();
        if (name.isEmpty() || permissions.isEmpty()) {
            messageLabel.setText("Role name and at least one permission are required.");
            return;
        }
        runAsync(() -> {
            apiClient.updateRole(selectedRole.getRoleId(), name, loggedInAdmin.getAgencyId(), permissions);
            return apiClient.getRoles();
        }, roles -> {
            updateRoleLists(roles);
            messageLabel.setText("Role updated.");
        });
    }

    private void deleteSelectedRole() {
        RoleSummary selectedRole = rolesList.getSelectionModel().getSelectedItem();
        if (selectedRole == null) {
            messageLabel.setText("Please select a role first.");
            return;
        }
        if (selectedRole.isSystemRole()) {
            messageLabel.setText("System roles like Super Admin cannot be deleted.");
            return;
        }
        runAsync(() -> {
            apiClient.deleteRole(selectedRole.getRoleId());
            return apiClient.getRoles();
        }, roles -> {
            updateRoleLists(roles);
            messageLabel.setText("Role deleted.");
        });
    }

    private void refreshRolesAndAdmins() {
        runAsync(() -> {
            List<RoleSummary> roles = apiClient.getRoles();
            List<AgencyAdminSummary> admins = can("MANAGE_ADMINS") ? apiClient.getAgencyAdmins() : new ArrayList<>();
            return List.of(roles, admins);
        }, result -> {
            updateRoleLists((List<RoleSummary>) result.get(0));
            adminsList.setItems(FXCollections.observableArrayList((List<AgencyAdminSummary>) result.get(1)));
            messageLabel.setText("Roles and admins refreshed.");
        });
    }

    private void updateRoleLists(List<RoleSummary> roles) {
        rolesList.setItems(FXCollections.observableArrayList(roles));
        adminRoleComboBox.setItems(FXCollections.observableArrayList(roles));
        assignRoleComboBox.setItems(FXCollections.observableArrayList(roles));
    }

    private void createAgencyAdmin() {
        RoleSummary selectedRole = adminRoleComboBox.getValue();
        if (selectedRole == null) {
            messageLabel.setText("Please choose a role for the new agency admin.");
            return;
        }
        if (adminFirstNameField.getText().isBlank() || adminLastNameField.getText().isBlank()
                || adminPasswordField.getText().isBlank() || adminEmailField.getText().isBlank()) {
            messageLabel.setText("First name, last name, email, and password are required.");
            return;
        }
        String birthDateText = adminBirthDateField.getText().trim();
        if (!isValidDate(birthDateText)) {
            messageLabel.setText("Birth date must use yyyy-MM-dd format.");
            return;
        }
        String gender = adminGenderComboBox.getValue();
        if (gender == null) {
            messageLabel.setText("Please choose a gender.");
            return;
        }
        AgencyAdminCreateRequest request = new AgencyAdminCreateRequest(
                adminFirstNameField.getText().trim(),
                adminLastNameField.getText().trim(),
                adminPasswordField.getText(),
                adminEmailField.getText().trim(),
                adminPhoneField.getText().trim(),
                LocalDate.parse(birthDateText),
                gender,
                loggedInAdmin.getAgencyId(),
                selectedRole.getRoleId()
        );
        runAsync(() -> {
            apiClient.createAgencyAdmin(request);
            List<AgencyAdminSummary> admins = apiClient.getAgencyAdmins();
            List<AgencyAdminSummary> recipients = can("SEND_MESSAGES") ? apiClient.getAgencyAdminConversationRecipients() : new ArrayList<>();
            return List.of(admins, recipients);
        }, result -> {
            List<AgencyAdminSummary> admins = (List<AgencyAdminSummary>) result.get(0);
            List<AgencyAdminSummary> adminRecipients = (List<AgencyAdminSummary>) result.get(1);
            adminsList.setItems(FXCollections.observableArrayList(admins));
            refreshAgencyAdminRecipientsInConversationDropdown(adminRecipients);
            adminFirstNameField.clear();
            adminLastNameField.clear();
            adminPasswordField.clear();
            adminEmailField.clear();
            adminPhoneField.clear();
            adminBirthDateField.clear();
            adminGenderComboBox.setValue(null);
            adminRoleComboBox.setValue(null);
            messageLabel.setText("Agency admin created.");
        });
    }

    private void assignRoleToSelectedAdmin() {
        AgencyAdminSummary selectedAdmin = adminsList.getSelectionModel().getSelectedItem();
        RoleSummary selectedRole = assignRoleComboBox.getValue();
        if (selectedAdmin == null || selectedRole == null) {
            messageLabel.setText("Please select an admin and a role.");
            return;
        }
        runAsync(() -> {
            apiClient.updateAgencyAdminRole(selectedAdmin, selectedRole.getRoleId());
            return apiClient.getAgencyAdmins();
        }, admins -> {
            adminsList.setItems(FXCollections.observableArrayList(admins));
            messageLabel.setText("Role assigned to agency admin.");
        });
    }

    private void deleteSelectedAdmin() {
        AgencyAdminSummary selectedAdmin = adminsList.getSelectionModel().getSelectedItem();
        if (selectedAdmin == null) {
            messageLabel.setText("Please select an agency admin first.");
            return;
        }
        if (selectedAdmin.getUserId().equals(loggedInAdmin.getUserId())) {
            messageLabel.setText("You cannot delete your own admin account from here.");
            return;
        }
        runAsync(() -> {
            apiClient.deleteAgencyAdmin(selectedAdmin.getUserId());
            return apiClient.getAgencyAdmins();
        }, admins -> {
            adminsList.setItems(FXCollections.observableArrayList(admins));
            messageLabel.setText("Agency admin deleted.");
        });
    }

    @FunctionalInterface
    private interface BackgroundTask<T> {
        T run() throws Exception;
    }

    @FunctionalInterface
    private interface UiSuccess<T> {
        void accept(T value);
    }

    private <T> void runAsync(BackgroundTask<T> task, UiSuccess<T> onSuccess) {
        Thread thread = new Thread(() -> {
            try {
                T result = task.run();
                Platform.runLater(() -> onSuccess.accept(result));
            } catch (Exception exception) {
                Platform.runLater(() -> messageLabel.setText(exception.getMessage()));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    public Parent getView() {
        return root;
    }
}
