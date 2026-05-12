package com.example.vehicleidentification;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;  // ← ADDED: Fix ClassNotFoundException
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class WorkshopDashboardController {

    @FXML private BorderPane rootPane;

    // Vehicle Form Fields
    @FXML private TextField regNumberField, makeField, modelField, ownerIdField;
    @FXML private DatePicker yearPicker;

    // Vehicle Table
    @FXML private TableView<Vehicle> vehiclesTable;
    @FXML private TableColumn<Vehicle, Integer> regNumberColumn;
    @FXML private TableColumn<Vehicle, String> makeColumn, modelColumn, ownerColumn;
    @FXML private TableColumn<Vehicle, LocalDate> yearColumn;
    @FXML private TableColumn<Vehicle, Void> vehicleActionColumn;

    // Service Form Fields
    @FXML private ComboBox<Vehicle> vehicleComboBox;
    @FXML private DatePicker serviceDatePicker;
    @FXML private ComboBox<String> serviceTypeComboBox;
    @FXML private TextArea descriptionArea;
    @FXML private TextField costField;

    // Service Table
    @FXML private TableView<ServiceRecord> servicesTable;
    @FXML private TableColumn<ServiceRecord, String> serviceVehicleColumn, serviceDateColumn, serviceTypeColumn, serviceDescColumn;
    @FXML private TableColumn<ServiceRecord, Integer> serviceCostColumn;
    @FXML private TableColumn<ServiceRecord, Void> serviceActionColumn;

    // Report Tables
    @FXML private TableView<Object[]> summaryTable;
    @FXML private TableColumn<Object[], Integer> summaryRegColumn, summaryCountColumn, summaryTotalColumn;
    @FXML private TableColumn<Object[], String> summaryVehicleColumn;

    @FXML private TableView<ServiceRecord> recentTable;
    @FXML private TableColumn<ServiceRecord, String> recentVehicleColumn, recentDateColumn, recentTypeColumn;
    @FXML private TableColumn<ServiceRecord, Integer> recentCostColumn;

    private User loggedInUser;

    public void setLoggedInUser(User user) {
        this.loggedInUser = user;
    }

    public void initialize() {
        setupVehicleTable();
        setupServiceTable();
        setupReportTables();
        loadData();
    }

    private void setupVehicleTable() {
        regNumberColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getRegistrationNumber()).asObject());
        makeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMake()));
        modelColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModel()));
        yearColumn.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getYear()));
        ownerColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getOwnerName() != null ? data.getValue().getOwnerName() : "N/A"
        ));

        // Action buttons (Edit/Delete) - NO INLINE STYLING
        vehicleActionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("✏️");
            private final Button deleteBtn = new Button("🗑️");
            private final HBox pane = new HBox(5, editBtn, deleteBtn);

            {
                // Removed inline styles - use CSS classes instead
                editBtn.getStyleClass().add("action-button");
                editBtn.getStyleClass().add("edit-button");
                deleteBtn.getStyleClass().add("action-button");
                deleteBtn.getStyleClass().add("delete-button");

                editBtn.setOnAction(e -> handleEditVehicle(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> handleDeleteVehicle(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    private void setupServiceTable() {
        serviceVehicleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVehicleInfo()));
        serviceDateColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getServiceDate() != null ? data.getValue().getServiceDate().toString() : ""
        ));
        serviceTypeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServiceType()));
        serviceDescColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getDescription() != null ?
                        (data.getValue().getDescription().length() > 30 ?
                                data.getValue().getDescription().substring(0, 30) + "..." :
                                data.getValue().getDescription()) : ""
        ));
        serviceCostColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCost()).asObject());

        // Delete button - NO INLINE STYLING
        serviceActionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("🗑️");
            {
                // Removed inline styles - use CSS classes instead
                deleteBtn.getStyleClass().add("action-button");
                deleteBtn.getStyleClass().add("delete-button");

                deleteBtn.setOnAction(e -> {
                    ServiceRecord sr = getTableView().getItems().get(getIndex());
                    try {
                        if (WorkshopDAO.deleteServiceRecord(sr.getServiceId())) {
                            showAlert("Success", "Service record deleted");
                            loadServices();
                        }
                    } catch (SQLException ex) {
                        showAlert("Error", "Failed to delete: " + ex.getMessage());
                    }
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
    }

    private void setupReportTables() {
        summaryRegColumn.setCellValueFactory(data -> new SimpleIntegerProperty((Integer) data.getValue()[0]).asObject());
        summaryVehicleColumn.setCellValueFactory(data -> new SimpleStringProperty((String) data.getValue()[1]));
        summaryCountColumn.setCellValueFactory(data -> new SimpleIntegerProperty((Integer) data.getValue()[2]).asObject());
        summaryTotalColumn.setCellValueFactory(data -> new SimpleIntegerProperty((Integer) data.getValue()[3]).asObject());

        recentVehicleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVehicleInfo()));
        recentDateColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getServiceDate() != null ? data.getValue().getServiceDate().toString() : ""
        ));
        recentTypeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getServiceType()));
        recentCostColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCost()).asObject());
    }

    private void loadData() {
        loadVehicles();
        loadServices();
        loadReports();
    }

    private void loadVehicles() {
        try {
            ObservableList<Vehicle> vehicles = WorkshopDAO.getAllVehicles();
            vehiclesTable.setItems(vehicles);
            // Also populate vehicle combo box for service form
            vehicleComboBox.setItems(vehicles);
            vehicleComboBox.setConverter(new StringConverter<>() {
                @Override
                public String toString(Vehicle v) {
                    return v != null ? v.toString() : "";
                }
                @Override
                public Vehicle fromString(String s) {
                    return null;
                }
            });
        } catch (SQLException e) {
            showAlert("Error", "Failed to load vehicles: " + e.getMessage());
        }
    }

    private void loadServices() {
        try {
            servicesTable.setItems(WorkshopDAO.getAllServiceRecords());
        } catch (SQLException e) {
            showAlert("Error", "Failed to load services: " + e.getMessage());
        }
    }

    private void loadReports() {
        try {
            summaryTable.setItems(WorkshopDAO.getVehicleServiceSummary());
            recentTable.setItems(WorkshopDAO.getRecentServices());
        } catch (SQLException e) {
            showAlert("Error", "Failed to load reports: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddVehicle() {
        try {
            int reg = Integer.parseInt(regNumberField.getText().trim());
            String make = makeField.getText().trim();
            String model = modelField.getText().trim();
            LocalDate year = yearPicker.getValue();
            Integer ownerId = ownerIdField.getText().isEmpty() ? null : Integer.parseInt(ownerIdField.getText());

            if (make.isEmpty() || model.isEmpty()) {
                showAlert("Error", "Please fill Make and Model");
                return;
            }

            if (WorkshopDAO.addVehicle(reg, make, model, year, ownerId)) {
                showAlert("Success", "Vehicle registered successfully!");
                clearVehicleForm();
                loadVehicles();
            } else {
                showAlert("Error", "Failed to register (registration number may exist)");
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Registration number and Owner ID must be valid numbers");
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    private void handleEditVehicle(Vehicle vehicle) {
        regNumberField.setText(String.valueOf(vehicle.getRegistrationNumber()));
        makeField.setText(vehicle.getMake());
        modelField.setText(vehicle.getModel());
        yearPicker.setValue(vehicle.getYear());
        ownerIdField.setText(vehicle.getOwnerId() != null ? vehicle.getOwnerId().toString() : "");

        showAlert("Info", "Edit: Update form fields and implement save logic");
    }

    private void handleDeleteVehicle(Vehicle vehicle) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete vehicle: " + vehicle.getRegistrationNumber() + "?");
        confirm.setContentText("This will also delete all associated service records.");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                if (WorkshopDAO.deleteVehicle(vehicle.getVehicleId())) {
                    showAlert("Success", "Vehicle deleted");
                    loadVehicles();
                    loadServices();
                }
            } catch (SQLException e) {
                showAlert("Error", "Failed to delete: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleAddService() {
        Vehicle selectedVehicle = vehicleComboBox.getValue();
        LocalDate serviceDate = serviceDatePicker.getValue();
        String serviceType = serviceTypeComboBox.getValue();
        String description = descriptionArea.getText().trim();
        int cost;

        try {
            cost = Integer.parseInt(costField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid cost (number)");
            return;
        }

        if (selectedVehicle == null || serviceDate == null || serviceType == null) {
            showAlert("Error", "Please fill all required fields");
            return;
        }

        try {
            if (WorkshopDAO.addServiceRecord(selectedVehicle.getVehicleId(), serviceDate, serviceType, description, cost)) {
                showAlert("Success", "Service record added!");
                clearServiceForm();
                loadServices();
                loadReports();
            }
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    private void clearVehicleForm() {
        regNumberField.clear();
        makeField.clear();
        modelField.clear();
        ownerIdField.clear();
        yearPicker.setValue(null);
    }

    private void clearServiceForm() {
        vehicleComboBox.setValue(null);
        serviceDatePicker.setValue(null);
        serviceTypeComboBox.setValue(null);
        descriptionArea.clear();
        costField.clear();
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
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}