package com.example.vehicleidentification;

import java.sql.*;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class PoliceDAO {

    // ========== REPORTS (Uses v_police_reports) ==========
    public static ObservableList<PoliceReport> getAllReports() throws SQLException {
        ObservableList<PoliceReport> list = FXCollections.observableArrayList();
        String q = "SELECT * FROM v_police_reports"; // 👈 Uses View
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(q)) {
            while (r.next()) list.add(new PoliceReport(
                    r.getInt("report_id"), r.getInt("vehicle_id"), r.getString("vehicle_name"),
                    r.getDate("report_date").toLocalDate(), r.getString("report_type"),
                    r.getString("description"), r.getString("officer_name")
            ));
        }
        return list;
    }

    public static boolean addReport(int vehicleId, LocalDate date, String type, String desc, String officer) throws SQLException {
        String q = "INSERT INTO policereport (vehicle_id, report_date, report_type, description, officer_name) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, vehicleId); p.setDate(2, Date.valueOf(date));
            p.setString(3, type); p.setString(4, desc); p.setString(5, officer);
            return p.executeUpdate() > 0;
        }
    }

    public static boolean deleteReport(int id) throws SQLException {
        String q = "DELETE FROM policereport WHERE report_id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, id); return p.executeUpdate() > 0;
        }
    }

    // ========== VIOLATIONS (Uses v_violations) ==========
    public static ObservableList<Violation> getAllViolations() throws SQLException {
        ObservableList<Violation> list = FXCollections.observableArrayList();
        String q = "SELECT * FROM v_violations"; // 👈 Uses View
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(q)) {
            while (r.next()) list.add(new Violation(
                    r.getInt("violation_id"), r.getInt("vehicle_id"), r.getString("vehicle_name"),
                    r.getDate("violation_date").toLocalDate(), r.getString("violation_type"),
                    r.getInt("fine_amount"), r.getString("status")
            ));
        }
        return list;
    }

    public static boolean addViolation(int vehicleId, LocalDate date, String type, int fine, String status) throws SQLException {
        // Uses Procedure instead of direct INSERT
        String q = "CALL sp_log_violation(?, ?, ?, ?, ?)"; // 👈 Uses Procedure
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, vehicleId); p.setDate(2, Date.valueOf(date));
            p.setString(3, type); p.setInt(4, fine); p.setString(5, status);
            p.execute();
            return true;
        }
    }

    public static boolean updateViolationStatus(int id, String newStatus) throws SQLException {
        String q = "UPDATE violation SET status = ? WHERE violation_id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            p.setString(1, newStatus); p.setInt(2, id);
            return p.executeUpdate() > 0;
        }
    }

    public static boolean deleteViolation(int id) throws SQLException {
        String q = "DELETE FROM violation WHERE violation_id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, id); return p.executeUpdate() > 0;
        }
    }

    // ========== SUMMARY (Uses v_police_summary) ==========
    public static ObservableList<Object[]> getPoliceSummary() throws SQLException {
        ObservableList<Object[]> list = FXCollections.observableArrayList();
        String q = "SELECT * FROM v_police_summary"; // 👈 Uses View
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(q)) {
            while (r.next()) list.add(new Object[]{
                    r.getString("registration_number") + " - " + r.getString("vehicle_name"),
                    r.getInt("total_reports"),
                    r.getInt("total_violations"),
                    r.getInt("total_fines"),
                    r.getInt("unpaid_count")
            });
        }
        return list;
    }

    public static ObservableList<Vehicle> getAllVehicles() throws SQLException {
        ObservableList<Vehicle> list = FXCollections.observableArrayList();
        String q = "SELECT vehicle_id, registration_number, make, model FROM vehicles ORDER BY registration_number";
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(q)) {
            while (r.next()) list.add(new Vehicle(r.getInt("vehicle_id"), r.getInt("registration_number"), r.getString("make"), r.getString("model"), null, null));
        }
        return list;
    }
}