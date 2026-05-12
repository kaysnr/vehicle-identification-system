package com.example.vehicleidentification;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML private StackPane rootPane;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button backButton;

    private String moduleType = "General";

    public void setModuleType(String moduleType) {
        this.moduleType = moduleType;
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please enter email and password");
            return;
        }

        try {
            // 🔍 Authenticate by EMAIL & verify role
            User user = AuthDAO.authenticate(email, password, moduleType);

            if (user != null) {
                navigateToModuleDashboard(user);
            } else {
                showAlert("Login Failed", "Unable to login, verify credentials or contact support.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to connect to database.");
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) rootPane.getScene().getWindow();
            Scene scene = new Scene(root, MainApp.getWidth(), MainApp.getHeight());
            scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System");
            stage.setResizable(false);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to go back to dashboard");
        }
    }

    private void navigateToModuleDashboard(User user) {
        try {
            String fxmlFile = "";
            String title = "";

            switch (moduleType.toLowerCase()) {
                case "workshop":
                    fxmlFile = "WorkshopDashboard.fxml";
                    title = "Workshop";
                    break;
                case "insurance":
                    fxmlFile = "InsuranceDashboard.fxml";
                    title = "Insurance";
                    break;
                case "police":
                    fxmlFile = "PoliceDashboard.fxml";
                    title = "Police";
                    break;
                case "customer":
                    fxmlFile = "CustomerDashboard.fxml";
                    title = "Customer";
                    break;
                case "admin":
                    fxmlFile = "AdminDashboard.fxml";
                    title = "Admin";
                    break;
                default:
                    fxmlFile = "Dashboard.fxml";
                    title = "Main";
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent dashboardRoot = loader.load();

            // Inject user into dashboard controller - supports BOTH controller types
            Object controller = loader.getController();
            if (controller instanceof ModuleDashboardController) {
                ((ModuleDashboardController) controller).setLoggedInUser(user);
            } else if (controller instanceof CustomerDashboardController) {
                ((CustomerDashboardController) controller).setLoggedInUser(user);  // ← NEW: Handle Customer controller
            }

            Stage stage = (Stage) rootPane.getScene().getWindow();
            Scene scene = new Scene(dashboardRoot, MainApp.getWidth(), MainApp.getHeight());
            scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle(title + " Dashboard - " + user.getFullName());
            stage.setResizable(false);
            stage.show();  // ← Ensure stage is shown

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Could not load dashboard: " + e.getMessage());
        }
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}