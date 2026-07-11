package org.example.hygeiafrontend.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ClientRegistrationTypeView {

    private final BorderPane root;

    public ClientRegistrationTypeView(
            Runnable onCompanyClientSelected,
            Runnable onIndividualClientSelected,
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

        Label title = new Label("Create Client Account");
        title.getStyleClass().add("form-title");

        Label subtitle = new Label("Choose the type of client profile you want to create");
        subtitle.getStyleClass().add("app-subtitle");

        VBox optionsBox = new VBox(16);
        optionsBox.setAlignment(Pos.CENTER);
        optionsBox.setMaxWidth(360);

        Button companyButton = new Button("Company Client");
        companyButton.getStyleClass().add("primary-button");
        companyButton.setMaxWidth(Double.MAX_VALUE);
        companyButton.setOnAction(event -> onCompanyClientSelected.run());

        Button individualButton = new Button("Individual Client");
        individualButton.getStyleClass().add("secondary-button");
        individualButton.setMaxWidth(Double.MAX_VALUE);
        individualButton.setOnAction(event -> onIndividualClientSelected.run());

        optionsBox.getChildren().addAll(companyButton, individualButton);

        card.getChildren().addAll(title, subtitle, optionsBox);

        root.setTop(topBar);
        root.setCenter(card);
    }

    public Parent getView() {
        return root;
    }
}