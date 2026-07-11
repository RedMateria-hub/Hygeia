package org.example.hygeiafrontend.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CreateAccountTypeView {

    private final BorderPane root;

    public CreateAccountTypeView(
            Runnable onAgencySelected,
            Runnable onClientSelected,
            Runnable onEmployeeSelected,
            Runnable onBack
    ) {
        root = new BorderPane();
        root.getStyleClass().add("home-root");

        Button backButton = new Button("← Back");
        backButton.getStyleClass().add("back-button");
        backButton.setOnAction(event -> onBack.run());

        HBox topBar = new HBox(backButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(24, 32, 0, 32));

        VBox card = new VBox(26);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(45));
        card.getStyleClass().add("home-card");

        Label title = new Label("Create Account");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label("Choose the type of profile you want to create");
        subtitle.getStyleClass().add("app-subtitle");

        VBox optionsBox = new VBox(16);
        optionsBox.setAlignment(Pos.CENTER);
        optionsBox.setMaxWidth(360);

        Button agencyButton = new Button("Agency Profile");
        agencyButton.getStyleClass().add("primary-button");
        agencyButton.setMaxWidth(Double.MAX_VALUE);
        agencyButton.setOnAction(event -> onAgencySelected.run());

        Button clientButton = new Button("Client Profile");
        clientButton.getStyleClass().add("secondary-button");
        clientButton.setMaxWidth(Double.MAX_VALUE);
        clientButton.setOnAction(event -> onClientSelected.run());

        Button employeeButton = new Button("Employee Profile");
        employeeButton.getStyleClass().add("secondary-button");
        employeeButton.setMaxWidth(Double.MAX_VALUE);
        employeeButton.setOnAction(event -> onEmployeeSelected.run());

        optionsBox.getChildren().addAll(
                agencyButton,
                clientButton,
                employeeButton
        );

        Label helperText = new Label("You can complete your profile details in the next step.");
        helperText.getStyleClass().add("helper-text");

        card.getChildren().addAll(
                title,
                subtitle,
                optionsBox,
                helperText
        );

        root.setTop(topBar);
        root.setCenter(card);
    }

    public Parent getView() {
        return root;
    }
}