package com.example.vehicleidentification;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;

public class AdminDashboardController {

    @FXML private BorderPane rootPane;
    @FXML private TextField newEmailField;
    @FXML private PasswordField newPasswordField;
    @FXML private TextField newNameField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> nameColumn;
    @FXML private TableColumn<User, String> roleColumn;
    @FXML private TableColumn<User, String> statusColumn;  // Changed from actionColumn
    @FXML private TableColumn<User, Void> actionColumn;     // For block/unblock button

    private User loggedInUser;

    public void setLoggedInUser(User user) {
        this.loggedInUser = user;
    }

    public void initialize() {
        loadUsers();
        setupTableColumns();
    }

    private void loadUsers() {
        try {
            ObservableList<User> users = AdminDAO.getAllUsers();
            usersTable.setItems(users);
        } catch (SQLException e) {
            showAlert("Error", "Failed to load users: " + e.getMessage());
        }
    }

    private void setupTableColumns() {
        emailColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFullName()));
        roleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRole()));

        // Status column (Active/Blocked)
        statusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().isBlocked() ? "🚫 Blocked" : "✅ Active")
        );

        // Block/Unblock button column
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button actionBtn = new Button();

            {
                actionBtn.setStyle("-fx-cursor: hand;");
                actionBtn.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    try {
                        if (user.isBlocked()) {
                            // Unblock user
                            if (AdminDAO.unblockUser(user.getId())) {
                                showAlert("Success", "User " + user.getEmail() + " has been UNBLOCKED");
                                loadUsers();
                            }
                        } else {
                            // Block user
                            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                            confirm.setTitle("Confirm Block");
                            confirm.setHeaderText("Block user: " + user.getEmail() + "?");
                            confirm.setContentText("This user will not be able to login.");

                            if (confirm.showAndWait().get() == ButtonType.OK) {
                                if (AdminDAO.blockUser(user.getId())) {
                                    showAlert("Success", "User " + user.getEmail() + " has been BLOCKED");
                                    loadUsers();
                                }
                            }
                        }
                    } catch (SQLException ex) {
                        showAlert("Error", "Database error: " + ex.getMessage());
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    User user = getTableView().getItems().get(getIndex());
                    if (user.isBlocked()) {
                        actionBtn.setText("✅ Unblock");
                        actionBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-cursor: hand;");
                    } else {
                        actionBtn.setText("🚫 Block");
                        actionBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-cursor: hand;");
                    }
                    setGraphic(actionBtn);
                }
            }
        });
    }

    @FXML
    private void handleAddUser() {
        String email = newEmailField.getText().trim();
        String password = newPasswordField.getText();
        String role = roleComboBox.getValue();
        String name = newNameField.getText().trim();

        if (email.isEmpty() || password.isEmpty() || role == null || name.isEmpty()) {
            showAlert("Error", "Please fill all fields");
            return;
        }

        try {
            if (AdminDAO.addUser(email, password, role, name)) {
                showAlert("Success", "User created successfully!");
                clearFields();
                loadUsers();
            } else {
                showAlert("Error", "Failed to create user (email may already exist)");
            }
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) rootPane.getScene().getWindow();
            Scene scene = new Scene(root, MainApp.getWidth(), MainApp.getHeight());
            scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System");

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to logout");
        }
    }

    private void clearFields() {
        newEmailField.clear();
        newPasswordField.clear();
        newNameField.clear();
        roleComboBox.setValue(null);
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}