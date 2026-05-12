package com.example.vehicleidentification;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class InsuranceDashboardController {

    @FXML private BorderPane rootPane;

    // Policy Form
    @FXML private ComboBox<Vehicle> vehicleComboBox;
    @FXML private TextField companyField, policyNumberField, coverageField;
    @FXML private DatePicker startDatePicker, endDatePicker;

    // Policy Table
    @FXML private TableView<InsurancePolicy> policiesTable;
    @FXML private TableColumn<InsurancePolicy, String> policyRegColumn, policyCompanyColumn, policyNumberColumn, policyStatusColumn;
    @FXML private TableColumn<InsurancePolicy, LocalDate> policyStartColumn, policyEndColumn;
    @FXML private TableColumn<InsurancePolicy, Void> policyActionColumn;

    // Claim Form
    @FXML private ComboBox<InsurancePolicy> policyComboBox;
    @FXML private DatePicker claimDatePicker;
    @FXML private TextField claimAmountField;
    @FXML private ComboBox<String> claimStatusComboBox;

    // Claim Table
    @FXML private TableView<Claim> claimsTable;
    @FXML private TableColumn<Claim, String> claimPolicyColumn, claimVehicleColumn, claimDateColumn, claimStatusColumn;
    @FXML private TableColumn<Claim, Integer> claimAmountColumn;
    @FXML private TableColumn<Claim, Void> claimActionColumn;

    // Report Table
    @FXML private TableView<Object[]> summaryTable;
    @FXML private TableColumn<Object[], String> summaryCompanyColumn, summaryClaimsColumn;
    @FXML private TableColumn<Object[], Integer> summaryPoliciesColumn, summaryAmountColumn;

    private User loggedInUser;

    public void setLoggedInUser(User user) {
        this.loggedInUser = user;
    }

    public void initialize() {
        setupPolicyTable();
        setupClaimTable();
        setupSummaryTable();
        setupClaimStatusCombo();
        loadData();
    }

    private void setupPolicyTable() {
        policyRegColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getRegistrationNumber() + " - " + data.getValue().getVehicleName()));
        policyCompanyColumn.setCellValueFactory(new PropertyValueFactory<>("insuranceCompany"));
        policyNumberColumn.setCellValueFactory(new PropertyValueFactory<>("policyNumber"));
        policyStartColumn.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        policyEndColumn.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        policyStatusColumn.setCellValueFactory(data -> {
            String status = data.getValue().getPolicyStatus();
            return new javafx.beans.property.SimpleStringProperty(status != null ?
                    (status.equals("Active") ? "✅ " + status :
                            status.equals("Expired") ? "❌ " + status : "⏳ " + status) : "");
        });

        // Action column - FIXED
        policyActionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("🗑️");

            {
                deleteBtn.getStyleClass().addAll("action-button", "delete-button");
                deleteBtn.setOnAction(e -> {
                    InsurancePolicy policy = getTableView().getItems().get(getIndex());
                    if (policy != null) {
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                                "Delete policy " + policy.getPolicyNumber() + "?");
                        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                            try {
                                if (InsuranceDAO.deletePolicy(policy.getPolicyId())) {
                                    showAlert("Success", "Policy deleted");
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
                    setGraphic(deleteBtn);
                }
            }
        });
    }

    private void setupClaimTable() {
        claimPolicyColumn.setCellValueFactory(new PropertyValueFactory<>("policyNumber"));
        claimVehicleColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleName"));
        claimDateColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getClaimDate() != null ? data.getValue().getClaimDate().toString() : ""));
        claimAmountColumn.setCellValueFactory(new PropertyValueFactory<>("claimAmount"));
        claimStatusColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getStatusDisplay()));

        // Action column with status dropdown - FIXED
        claimActionColumn.setCellFactory(param -> new TableCell<>() {
            private final ComboBox<String> statusCombo = new ComboBox<>();

            {
                statusCombo.getItems().addAll("pending", "Approved", "Rejected");
                statusCombo.setPrefWidth(100);
                statusCombo.setOnAction(e -> {
                    Claim claim = getTableView().getItems().get(getIndex());
                    if (claim != null) {
                        String newStatus = statusCombo.getValue();
                        if (newStatus != null && !newStatus.equals(claim.getStatus())) {
                            try {
                                if (InsuranceDAO.updateClaimStatus(claim.getClaimId(), newStatus)) {
                                    showAlert("Success", "Claim status updated to " + newStatus);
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
                    Claim claim = getTableView().getItems().get(getIndex());
                    if (claim != null) {
                        statusCombo.setValue(claim.getStatus());
                    }
                    setGraphic(statusCombo);
                }
            }
        });
    }

    private void setupSummaryTable() {
        summaryCompanyColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty((String) data.getValue()[0]));
        summaryPoliciesColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>((Integer) data.getValue()[1]));
        summaryClaimsColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        (Integer) data.getValue()[2] + " (" + (Integer) data.getValue()[4] + " approved)"));
        summaryAmountColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>((Integer) data.getValue()[3]));
    }

    private void setupClaimStatusCombo() {
        claimStatusComboBox.getItems().addAll("pending", "Approved", "Rejected");
        claimStatusComboBox.setValue("pending");
    }

    private void loadData() {
        try {
            // Load vehicles for policy form
            ObservableList<Vehicle> vehicles = InsuranceDAO.getAllVehicles();
            vehicleComboBox.setItems(vehicles);
            vehicleComboBox.setConverter(new StringConverter<>() {
                @Override public String toString(Vehicle v) { return v != null ? v.toString() : ""; }
                @Override public Vehicle fromString(String s) { return null; }
            });

            // Load policies
            policiesTable.setItems(InsuranceDAO.getAllPolicies());

            // Load policies for claim form
            policyComboBox.setItems(InsuranceDAO.getAllPolicies());
            policyComboBox.setConverter(new StringConverter<>() {
                @Override public String toString(InsurancePolicy p) { return p != null ? p.toString() : ""; }
                @Override public InsurancePolicy fromString(String s) { return null; }
            });

            // Load claims
            claimsTable.setItems(InsuranceDAO.getAllClaims());

            // Load summary report
            summaryTable.setItems(InsuranceDAO.getInsuranceSummary());

        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleAddPolicy() {
        Vehicle selectedVehicle = vehicleComboBox.getValue();
        String company = companyField.getText().trim();
        String policyNumber = policyNumberField.getText().trim();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String coverage = coverageField.getText().trim();

        if (selectedVehicle == null || company.isEmpty() || policyNumber.isEmpty() ||
                startDate == null || endDate == null) {
            showAlert("Error", "Please fill all required fields");
            return;
        }

        try {
            if (InsuranceDAO.addPolicy(selectedVehicle.getVehicleId(), company, policyNumber,
                    startDate, endDate, coverage)) {
                showAlert("Success", "Policy created successfully!");
                clearPolicyForm();
                loadData();
            }
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleSubmitClaim() {
        InsurancePolicy selectedPolicy = policyComboBox.getValue();
        LocalDate claimDate = claimDatePicker.getValue();
        int amount;
        String status = claimStatusComboBox.getValue();

        try {
            amount = Integer.parseInt(claimAmountField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid claim amount");
            return;
        }

        if (selectedPolicy == null || claimDate == null || status == null) {
            showAlert("Error", "Please fill all required fields");
            return;
        }

        try {
            if (InsuranceDAO.submitClaim(selectedPolicy.getPolicyId(), claimDate, amount, status)) {
                showAlert("Success", "Claim submitted!");
                clearClaimForm();
                loadData();
            }
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    private void clearPolicyForm() {
        vehicleComboBox.setValue(null);
        companyField.clear();
        policyNumberField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        coverageField.clear();
    }

    private void clearClaimForm() {
        policyComboBox.setValue(null);
        claimDatePicker.setValue(null);
        claimAmountField.clear();
        claimStatusComboBox.setValue("pending");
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