package org.example.hygeiafrontend.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class HomePageView {

    private final BorderPane root;

    public HomePageView(Runnable onCreateAccount, Runnable onLogin) {
        root = new BorderPane();
        root.getStyleClass().add("home-root");

        VBox card = new VBox(24);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(45));
        card.getStyleClass().add("home-card");

        Label appName = new Label("Hygeia");
        appName.getStyleClass().add("app-title");

        Label subtitle = new Label("Medical Agency Management System");
        subtitle.getStyleClass().add("app-subtitle");

        Label question = new Label("What would you like to do?");
        question.getStyleClass().add("question-label");

        Button createAccountButton = new Button("Create New Account");
        createAccountButton.getStyleClass().add("primary-button");
        createAccountButton.setMaxWidth(Double.MAX_VALUE);
        createAccountButton.setOnAction(event -> onCreateAccount.run());

        Button loginButton = new Button("Log In");
        loginButton.getStyleClass().add("secondary-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(event -> onLogin.run());

        VBox buttonBox = new VBox(14);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setMaxWidth(320);
        buttonBox.getChildren().addAll(createAccountButton, loginButton);

        card.getChildren().addAll(
                appName,
                subtitle,
                question,
                buttonBox
        );

        root.setCenter(card);
    }

    public Parent getView() {
        return root;
    }
}