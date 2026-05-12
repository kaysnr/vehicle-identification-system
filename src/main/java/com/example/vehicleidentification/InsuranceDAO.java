package com.example.vehicleidentification;

import java.sql.*;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class InsuranceDAO {

    // ========== POLICY OPERATIONS (Using Views) ==========

    public static ObservableList<InsurancePolicy> getAllPolicies() throws SQLException {
        ObservableList<InsurancePolicy> policies = FXCollections.observableArrayList();
        String query = "SELECT * FROM v_insurance_policies";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                policies.add(new InsurancePolicy(
                        rs.getInt("policy_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("vehicle_name"),
                        rs.getInt("registration_number"),
                        rs.getString("insurance_company"),
                        rs.getString("policy_number"),
                        rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : null,
                        rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null,
                        rs.getString("coverage_details"),
                        rs.getString("policy_status")
                ));
            }
        }
        return policies;
    }

    public static boolean addPolicy(int vehicleId, String company, String policyNumber,
                                    LocalDate startDate, LocalDate endDate, String coverage) throws SQLException {
        String query = "SELECT fn_add_insurance_policy(?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, vehicleId);
            stmt.setString(2, company);
            stmt.setString(3, policyNumber);
            stmt.setDate(4, startDate != null ? Date.valueOf(startDate) : null);
            stmt.setDate(5, endDate != null ? Date.valueOf(endDate) : null);
            stmt.setString(6, coverage);

            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }

    public static boolean deletePolicy(int policyId) throws SQLException {
        String query = "DELETE FROM insurancepolicy WHERE policy_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, policyId);
            return stmt.executeUpdate() > 0;
        }
    }

    public static ObservableList<InsurancePolicy> getPoliciesByVehicle(int vehicleId) throws SQLException {
        ObservableList<InsurancePolicy> policies = FXCollections.observableArrayList();
        String query = "SELECT * FROM v_insurance_policies WHERE vehicle_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, vehicleId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                policies.add(new InsurancePolicy(
                        rs.getInt("policy_id"), rs.getInt("vehicle_id"),
                        rs.getString("vehicle_name"), rs.getInt("registration_number"),
                        rs.getString("insurance_company"), rs.getString("policy_number"),
                        rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : null,
                        rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null,
                        rs.getString("coverage_details"), rs.getString("policy_status")
                ));
            }
        }
        return policies;
    }

    // ========== CLAIM OPERATIONS (Using Functions) ==========

    public static ObservableList<Claim> getAllClaims() throws SQLException {
        ObservableList<Claim> claims = FXCollections.observableArrayList();
        String query = "SELECT * FROM v_insurance_claims";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                claims.add(new Claim(
                        rs.getInt("claim_id"),
                        rs.getInt("policy_id"),
                        rs.getString("policy_number"),
                        rs.getString("vehicle_name"),
                        rs.getInt("registration_number"),
                        rs.getDate("claim_date") != null ? rs.getDate("claim_date").toLocalDate() : null,
                        rs.getInt("claim_amount"),
                        rs.getString("status"),
                        rs.getString("status_display")
                ));
            }
        }
        return claims;
    }

    public static boolean submitClaim(int policyId, LocalDate claimDate, int amount, String status) throws SQLException {
        String query = "SELECT fn_submit_claim(?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, policyId);
            stmt.setDate(2, claimDate != null ? Date.valueOf(claimDate) : null);
            stmt.setInt(3, amount);
            stmt.setString(4, status);

            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }

    public static boolean updateClaimStatus(int claimId, String newStatus) throws SQLException {
        String query = "SELECT fn_update_claim_status(?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, claimId);
            stmt.setString(2, newStatus);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getBoolean(1);
        }
    }

    public static boolean deleteClaim(int claimId) throws SQLException {
        String query = "DELETE FROM claim WHERE claim_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, claimId);
            return stmt.executeUpdate() > 0;
        }
    }

    // ========== REPORTS (Using Views) ==========

    public static ObservableList<Object[]> getInsuranceSummary() throws SQLException {
        ObservableList<Object[]> summary = FXCollections.observableArrayList();
        String query = "SELECT * FROM v_insurance_summary";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                summary.add(new Object[]{
                        rs.getString("insurance_company"),
                        rs.getInt("total_policies"),
                        rs.getInt("total_claims"),
                        rs.getInt("total_claim_amount"),
                        rs.getInt("approved_claims")
                });
            }
        }
        return summary;
    }

    public static ObservableList<InsurancePolicy> getExpiringPolicies() throws SQLException {
        ObservableList<InsurancePolicy> policies = FXCollections.observableArrayList();
        String query = "SELECT * FROM v_expiring_policies";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                policies.add(new InsurancePolicy(
                        rs.getInt("policy_id"), rs.getInt("vehicle_id"),
                        rs.getString("vehicle_name"), rs.getInt("registration_number"),
                        rs.getString("insurance_company"), rs.getString("policy_number"),
                        null, rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null,
                        null, rs.getInt("days_until_expiry") + " days"
                ));
            }
        }
        return policies;
    }

    // Get all vehicles for policy dropdown
    public static ObservableList<Vehicle> getAllVehicles() throws SQLException {
        ObservableList<Vehicle> vehicles = FXCollections.observableArrayList();
        String query = "SELECT vehicle_id, registration_number, make, model FROM vehicles ORDER BY registration_number";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                vehicles.add(new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getInt("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        null, null
                ));
            }
        }
        return vehicles;
    }
}