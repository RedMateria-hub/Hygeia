package org.example.hygeiafrontend;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.hygeiafrontend.models.LoginResponse;
import org.example.hygeiafrontend.views.*;
import javafx.scene.control.Alert;

public class HygeiaApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        showHomePage();

        primaryStage.setTitle("Hygeia");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    private void showHomePage() {
        HomePageView homePageView = new HomePageView(
                this::showCreateAccountPage,
                this::showLoginPage
        );

        Scene scene = new Scene(homePageView.getView(), 1000, 650);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }

    private void showCreateAccountPage() {
        CreateAccountTypeView createAccountTypeView = new CreateAccountTypeView(
                this::showAgencyCreateAccountPage,
                this::showClientCreateAccountPage,
                this::showEmployeeCreateAccountPage,
                this::showHomePage
        );

        Scene scene = new Scene(createAccountTypeView.getView(), 1000, 650);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }

    private void showAgencyCreateAccountPage() {
        AgencyRegistrationView agencyRegistrationView = new AgencyRegistrationView(
                this::showCreateAccountPage,
                this::showLoginPage
        );

        Scene scene = new Scene(agencyRegistrationView.getView(), 1000, 650);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }

    private void showClientCreateAccountPage() {
        ClientRegistrationTypeView clientRegistrationTypeView = new ClientRegistrationTypeView(
                this::showCompanyClientCreateAccountPage,
                this::showIndividualClientCreateAccountPage,
                this::showCreateAccountPage
        );

        Scene scene = new Scene(clientRegistrationTypeView.getView(), 1000, 650);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }

    private void showCompanyClientCreateAccountPage() {
        CompanyClientRegistrationView companyClientRegistrationView =
                new CompanyClientRegistrationView(
                        this::showClientCreateAccountPage,
                        this::showLoginPage
                );

        Scene scene = new Scene(companyClientRegistrationView.getView(), 1000, 650);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }

    private void showIndividualClientCreateAccountPage() {
        IndividualClientRegistrationView individualClientRegistrationView =
                new IndividualClientRegistrationView(
                        this::showClientCreateAccountPage,
                        this::showLoginPage
                );

        Scene scene = new Scene(individualClientRegistrationView.getView(), 1000, 650);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }

    private void showEmployeeCreateAccountPage() {
        EmployeeRegistrationView employeeRegistrationView =
                new EmployeeRegistrationView(
                        this::showCreateAccountPage,
                        this::showLoginPage
                );

        Scene scene = new Scene(employeeRegistrationView.getView(), 1000, 650);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }

    private void showLoginPage() {
        LoginView loginView = new LoginView(
                this::showHomePage,
                this::handleLoginSuccess
        );

        Scene scene = new Scene(loginView.getView(), 1000, 650);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }

    private void handleLoginSuccess(LoginResponse loginResponse) {
        if (loginResponse.isAgencyAdmin()) {
            showAgencyAdminDashboard(loginResponse);
            return;
        }

        if (loginResponse.isClientUser()) {
            showClientUserDashboard(loginResponse);
            return;
        }

        if (loginResponse.isEmployee()) {
            showEmployeeDashboard(loginResponse);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Error");
        alert.setHeaderText("Unknown user role");
        alert.setContentText("The server returned this role: " + loginResponse.getRole());
        alert.showAndWait();
    }

    private void showClientUserDashboard(LoginResponse loginResponse) {
        ClientUserDashboardView dashboardView = new ClientUserDashboardView(
                loginResponse,
                this::showHomePage
        );

        Scene scene = new Scene(dashboardView.getView(), 1100, 720);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }

    private void showAgencyAdminDashboard(LoginResponse loginResponse) {
        AgencyAdminDashboardView dashboardView = new AgencyAdminDashboardView(
                loginResponse,
                this::showHomePage
        );

        Scene scene = new Scene(dashboardView.getView(), 1100, 720);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }

    private void showEmployeeDashboard(LoginResponse loginResponse) {
        EmployeeDashboardView employeeDashboardView = new EmployeeDashboardView(
                loginResponse,
                this::showHomePage
        );

        Scene scene = new Scene(employeeDashboardView.getView(), 1100, 720);

        String css = getClass()
                .getResource("/styles/home.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
    }
}