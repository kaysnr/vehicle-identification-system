package com.example.vehicleidentification;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.sql.SQLException;

public class CustomerDashboardController {

    @FXML private BorderPane rootPane;

    // Vehicles Table
    @FXML private TableView<Vehicle> vehiclesTable;
    @FXML private TableColumn<Vehicle, Integer> regNumberColumn;
    @FXML private TableColumn<Vehicle, String> makeColumn, modelColumn;
    @FXML private TableColumn<Vehicle, Integer> yearColumn;
    @FXML private TableColumn<Vehicle, Integer> serviceCountColumn;

    // Queries Table
    @FXML private TableView<CustomerQuery> queriesTable;
    @FXML private TableColumn<CustomerQuery, String> queryVehicleColumn, queryDateColumn, queryTextColumn, statusColumn, responseColumn;

    // Query Form
    @FXML private ComboBox<Vehicle> vehicleComboBox;
    @FXML private TextArea queryTextArea;
    @FXML private Button submitQueryButton;

    private User loggedInUser;
    private int customerId = -1;
    private boolean dataLoaded = false;  // ← NEW: Prevent duplicate loads

    public void setLoggedInUser(User user) {
        this.loggedInUser = user;
        // Load data ONLY after user is set AND not already loaded
        if (user != null && !dataLoaded) {
            loadCustomerData();
            dataLoaded = true;
        }
    }

    public void initialize() {
        System.out.println("🔧 CustomerDashboard: initialize() called");
        setupVehiclesTable();
        setupQueriesTable();
        // REMOVED: loadCustomerData() - now called by setLoggedInUser() instead
    }

    private void setupVehiclesTable() {
        regNumberColumn.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getRegistrationNumber()));
        makeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMake()));
        modelColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModel()));
        yearColumn.setCellValueFactory(data -> new SimpleObjectProperty<>(
                data.getValue().getYear() != null ? data.getValue().getYear().getYear() : 0));
        serviceCountColumn.setCellValueFactory(data -> {
            try {
                return new SimpleObjectProperty<>(WorkshopDAO.getServiceCount(data.getValue().getVehicleId()));
            } catch (SQLException e) {
                return new SimpleObjectProperty<>(0);
            }
        });
    }

    private void setupQueriesTable() {
        queryVehicleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVehicleName()));
        queryDateColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getQueryDate() != null ? data.getValue().getQueryDate().toString() : ""));
        queryTextColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getQueryText()));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        responseColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getResponseText() != null ? data.getValue().getResponseText() : "-"));
    }

    private void loadCustomerData() {
        System.out.println("📊 CustomerDashboard: loadCustomerData() - user = " + (loggedInUser != null ? loggedInUser.getEmail() : "null"));

        if (loggedInUser == null) {
            System.out.println("❌ CustomerDashboard: loggedInUser is null, skipping data load");
            return;
        }

        try {
            System.out.println("🔍 Looking up customer ID for: " + loggedInUser.getEmail());
            customerId = CustomerDAO.getCustomerIdByEmail(loggedInUser.getEmail());
            System.out.println("📊 Found customerId = " + customerId);

            if (customerId == -1) {
                showAlert("Error", "Customer record not found for: " + loggedInUser.getEmail() + "\n\nPlease contact admin.");
                return;
            }

            System.out.println("🚗 Loading vehicles for customerId = " + customerId);
            ObservableList<Vehicle> vehicles = CustomerDAO.getCustomerVehicles(customerId);
            System.out.println("📊 Loaded " + vehicles.size() + " vehicles");

            vehiclesTable.setItems(vehicles);

            // Populate combo box
            vehicleComboBox.setItems(vehicles);
            vehicleComboBox.setConverter(new StringConverter<>() {
                @Override public String toString(Vehicle v) { return v != null ? v.toString() : ""; }
                @Override public Vehicle fromString(String s) { return null; }
            });

            System.out.println("📝 Loading queries...");
            loadQueries();

        } catch (SQLException e) {
            System.out.println("❌ Database error: " + e.getMessage());
            e.printStackTrace();
            showAlert("Database Error", e.getMessage());
        }
    }

    private void loadQueries() {
        try {
            ObservableList<CustomerQuery> queries = CustomerDAO.getCustomerQueries(customerId);
            System.out.println("📊 Loaded " + queries.size() + " queries");
            queriesTable.setItems(queries);
        } catch (SQLException e) {
            System.out.println("❌ Query load error: " + e.getMessage());
            showAlert("Error", "Failed to load queries: " + e.getMessage());
        }
    }

    @FXML
    private void handleSubmitQuery() {
        Vehicle selectedVehicle = vehicleComboBox.getValue();
        String queryText = queryTextArea.getText().trim();

        if (selectedVehicle == null || queryText.isEmpty()) {
            showAlert("Error", "Please select a vehicle and enter your query");
            return;
        }

        if (queryText.length() > 100) {
            showAlert("Error", "Query cannot exceed 100 characters");
            return;
        }

        try {
            if (CustomerDAO.submitQuery(customerId, selectedVehicle.getVehicleId(), queryText)) {
                showAlert("Success", "Query submitted successfully!");
                queryTextArea.clear();
                loadQueries();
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

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(msg); alert.showAndWait();
    }
}