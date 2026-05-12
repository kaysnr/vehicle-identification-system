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
import java.time.LocalDate;

public class PoliceDashboardController {

    @FXML private BorderPane rootPane;

    // Report Form
    @FXML private ComboBox<Vehicle> reportVehicleCombo;
    @FXML private DatePicker reportDatePicker;
    @FXML private ComboBox<String> reportTypeCombo;
    @FXML private TextArea reportDescArea;
    @FXML private TextField officerField;

    // Report Table
    @FXML private TableView<PoliceReport> reportsTable;
    @FXML private TableColumn<PoliceReport, String> reportVehicleCol, reportDateCol, reportTypeCol, officerCol;
    @FXML private TableColumn<PoliceReport, Void> reportActionCol;

    // Violation Form
    @FXML private ComboBox<Vehicle> violVehicleCombo;
    @FXML private DatePicker violDatePicker;
    @FXML private TextField violTypeField, violFineField;
    @FXML private ComboBox<String> violStatusCombo;

    // Violation Table
    @FXML private TableView<Violation> violationsTable;
    @FXML private TableColumn<Violation, String> violVehicleCol, violDateCol, violTypeCol, violStatusCol;
    @FXML private TableColumn<Violation, Integer> violFineCol;
    @FXML private TableColumn<Violation, Void> violActionCol;

    private User loggedInUser;

    public void setLoggedInUser(User user) { this.loggedInUser = user; }

    public void initialize() {
        setupReportTable();
        setupViolationTable();
        setupForms();
        loadData();
    }

    private void setupReportTable() {
        reportVehicleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVehicleName()));
        reportDateCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getReportDate() != null ? d.getValue().getReportDate().toString() : ""));
        reportTypeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getReportType()));
        officerCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOfficerName()));

        // Action column - Delete button
        reportActionCol.setCellFactory(param -> new TableCell<>() {
            private final Button delBtn = new Button("🗑️");
            {
                delBtn.getStyleClass().addAll("action-button", "delete-button");
                delBtn.setOnAction(e -> {
                    PoliceReport r = getTableView().getItems().get(getIndex());
                    if (r != null) {
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete this report?");
                        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                            try {
                                if (PoliceDAO.deleteReport(r.getReportId())) {
                                    showAlert("Success", "Report deleted");
                                    loadData();
                                }
                            } catch (SQLException ex) {
                                showAlert("Error", ex.getMessage());
                            }
                        }
                    }
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : delBtn);
            }
        });
    }

    private void setupViolationTable() {
        violVehicleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVehicleName()));
        violDateCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getViolationDate() != null ? d.getValue().getViolationDate().toString() : ""));
        violTypeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getViolationType()));
        violFineCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getFineAmount()));
        violStatusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        // Action column - Status update ComboBox
        violActionCol.setCellFactory(param -> new TableCell<>() {
            private final ComboBox<String> statusCombo = new ComboBox<>();
            {
                statusCombo.getItems().addAll("Paid", "Unpaid");
                statusCombo.setPrefWidth(90);
                statusCombo.setOnAction(e -> {
                    Violation v = getTableView().getItems().get(getIndex());
                    if (v != null) {
                        String newStatus = statusCombo.getValue();
                        if (newStatus != null && !newStatus.equals(v.getStatus())) {
                            try {
                                if (PoliceDAO.updateViolationStatus(v.getViolationId(), newStatus)) {
                                    showAlert("Success", "Status updated to " + newStatus);
                                    loadData();
                                }
                            } catch (SQLException ex) {
                                showAlert("Error", ex.getMessage());
                            }
                        }
                    }
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Violation v = getTableView().getItems().get(getIndex());
                    if (v != null) {
                        statusCombo.setValue(v.getStatus());
                    }
                    setGraphic(statusCombo);
                }
            }
        });
    }

    private void setupForms() {
        // Report type combo
        reportTypeCombo.getItems().addAll("Accident", "Theft", "Vandalism", "Other");
        reportTypeCombo.setValue("Accident");

        // Violation status combo
        violStatusCombo.getItems().addAll("Unpaid", "Paid");
        violStatusCombo.setValue("Unpaid");
    }

    private void loadData() {
        try {
            // Load vehicles for both forms
            ObservableList<Vehicle> vehicles = PoliceDAO.getAllVehicles();

            reportVehicleCombo.setItems(vehicles);
            reportVehicleCombo.setConverter(new StringConverter<>() {
                public String toString(Vehicle v) { return v != null ? v.toString() : ""; }
                public Vehicle fromString(String s) { return null; }
            });

            violVehicleCombo.setItems(vehicles);
            violVehicleCombo.setConverter(new StringConverter<>() {
                public String toString(Vehicle v) { return v != null ? v.toString() : ""; }
                public Vehicle fromString(String s) { return null; }
            });

            // Load data
            reportsTable.setItems(PoliceDAO.getAllReports());
            violationsTable.setItems(PoliceDAO.getAllViolations());

        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleAddReport() {
        Vehicle v = reportVehicleCombo.getValue();
        LocalDate d = reportDatePicker.getValue();
        String t = reportTypeCombo.getValue();
        String desc = reportDescArea.getText().trim();
        String off = officerField.getText().trim();

        if (v == null || d == null || t == null || off.isEmpty()) {
            showAlert("Error", "Please fill all required fields");
            return;
        }

        try {
            if (PoliceDAO.addReport(v.getVehicleId(), d, t, desc, off)) {
                showAlert("Success", "Police report added successfully");
                reportDescArea.clear();
                officerField.clear();
                loadData();
            }
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleAddViolation() {
        Vehicle v = violVehicleCombo.getValue();
        LocalDate d = violDatePicker.getValue();
        String t = violTypeField.getText().trim();
        String s = violStatusCombo.getValue();
        int fine;

        try {
            fine = Integer.parseInt(violFineField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid fine amount");
            return;
        }

        if (v == null || d == null || t.isEmpty()) {
            showAlert("Error", "Please fill all required fields");
            return;
        }

        try {
            if (PoliceDAO.addViolation(v.getVehicleId(), d, t, fine, s)) {
                showAlert("Success", "Violation issued successfully");
                violTypeField.clear();
                violFineField.clear();
                loadData();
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
            showAlert("Error", "Failed to logout");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}