package com.example.vehicleidentification;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import java.io.IOException;

public class DashboardController {

    @FXML private BorderPane rootPane;
    @FXML private Button loginButton;

    @FXML
    private void goToWorkshopLogin() { openLogin("Workshop"); }

    @FXML
    private void goToInsuranceLogin() { openLogin("Insurance"); }

    @FXML
    private void goToPoliceLogin() { openLogin("Police"); }

    @FXML
    private void goToCustomerLogin() { openLogin("Customer"); }

    @FXML
    private void goToAdminLogin() { openLogin("Admin"); }  // ← NEW: Admin login handler

    @FXML
    private void handleLoginNav() { openLogin("General"); }

    private void openLogin(String module) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Parent loginRoot = loader.load();

            LoginController controller = loader.getController();
            controller.setModuleType(module);

            Stage stage = (Stage) rootPane.getScene().getWindow();
            Scene scene = new Scene(loginRoot, MainApp.getWidth(), MainApp.getHeight());
            scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Login - " + module);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot load login screen");
        }
    }

    @FXML private void handleHome() { showAlert("Home", "Welcome to VIS"); }
    @FXML private void handleModules() { showAlert("Modules", "Select a module above"); }
    @FXML private void handleAbout() { showAlert("About", "Vehicle Identification System"); }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}