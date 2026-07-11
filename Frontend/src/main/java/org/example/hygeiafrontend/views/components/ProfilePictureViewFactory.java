package org.example.hygeiafrontend.views.components;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;

public final class ProfilePictureViewFactory {

    private static final String BASE_URL = "http://localhost:8080";

    private ProfilePictureViewFactory() { }

    public static Node avatar(String profilePictureUrl, double size) {
        StackPane container = new StackPane();
        container.setMinSize(size, size);
        container.setPrefSize(size, size);
        container.setMaxSize(size, size);
        container.setAlignment(Pos.CENTER);
        container.getStyleClass().add("profile-avatar");

        double radius = Math.max(8, size * 0.22);
        container.setBackground(new Background(new BackgroundFill(Color.web("#F3F4F6"), new CornerRadii(radius), null)));
        container.setBorder(new Border(new BorderStroke(Color.web("#D1D5DB"), BorderStrokeStyle.SOLID, new CornerRadii(radius), new BorderWidths(1))));

        if (profilePictureUrl != null && !profilePictureUrl.isBlank()) {
            try {
                ImageView imageView = new ImageView(new Image(toAbsoluteUrl(profilePictureUrl), true));

                // Use contain-style sizing instead of crop-style sizing.
                // This keeps the whole picture visible even for tall/wide photos.
                double imageSize = Math.max(1, size - 6);
                imageView.setFitWidth(imageSize);
                imageView.setFitHeight(imageSize);
                imageView.setPreserveRatio(true);
                imageView.setSmooth(true);
                imageView.setCache(true);
                imageView.setClip(null);
                imageView.getStyleClass().add("profile-avatar-image");

                container.getChildren().add(imageView);
                return container;
            } catch (Exception ignored) {
                // Fall through to placeholder.
            }
        }

        Label placeholder = new Label("👤");
        placeholder.getStyleClass().add("profile-avatar-placeholder");
        placeholder.setAlignment(Pos.CENTER);
        placeholder.setMaxSize(size, size);
        container.getChildren().add(placeholder);
        return container;
    }

    public static String toAbsoluteUrl(String profilePictureUrl) {
        if (profilePictureUrl == null || profilePictureUrl.isBlank()) {
            return "";
        }
        if (profilePictureUrl.startsWith("http://") || profilePictureUrl.startsWith("https://") || profilePictureUrl.startsWith("file:")) {
            return profilePictureUrl;
        }
        if (profilePictureUrl.startsWith("/")) {
            return BASE_URL + profilePictureUrl;
        }
        return BASE_URL + "/" + profilePictureUrl;
    }

    public static String profilePictureUrlOf(Object item) {
        if (item instanceof org.example.hygeiafrontend.models.AgencyAdminSummary agencyAdmin) {
            return agencyAdmin.getProfilePictureUrl();
        }
        if (item instanceof org.example.hygeiafrontend.models.EmployeeSummary employee) {
            return employee.getProfilePictureUrl();
        }
        if (item instanceof org.example.hygeiafrontend.models.ClientUserSummary clientUser) {
            return clientUser.getProfilePictureUrl();
        }
        return "";
    }
}
