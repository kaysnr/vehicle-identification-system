package com.example.vehicleidentification;

import java.sql.*;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class WorkshopDAO {

    // ========== VEHICLE OPERATIONS (Using Views) ==========

    public static ObservableList<Vehicle> getAllVehicles() throws SQLException {
        ObservableList<Vehicle> vehicles = FXCollections.observableArrayList();
        // Using VIEW instead of JOIN query
        String query = "SELECT * FROM v_vehicle_details ORDER BY registration_number";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Vehicle v = new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getInt("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getDate("year") != null ? rs.getDate("year").toLocalDate() : null,
                        rs.getObject("owner_id", Integer.class)
                );
                v.setOwnerName(rs.getString("owner_name"));
                vehicles.add(v);
            }
        }
        return vehicles;
    }

    public static boolean addVehicle(int regNumber, String make, String model, LocalDate year, Integer ownerId) throws SQLException {
        String query = "INSERT INTO vehicles (registration_number, make, model, year, owner_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, regNumber);
            stmt.setString(2, make);
            stmt.setString(3, model);
            stmt.setDate(4, year != null ? Date.valueOf(year) : null);
            if (ownerId != null) stmt.setInt(5, ownerId);
            else stmt.setNull(5, Types.INTEGER);

            return stmt.executeUpdate() > 0;
        }
    }

    public static boolean deleteVehicle(int vehicleId) throws SQLException {
        String query = "DELETE FROM vehicles WHERE vehicle_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, vehicleId);
            return stmt.executeUpdate() > 0;
        }
    }

    // ========== SERVICE RECORD OPERATIONS (Using Functions) ==========

    public static ObservableList<ServiceRecord> getAllServiceRecords() throws SQLException {
        ObservableList<ServiceRecord> records = FXCollections.observableArrayList();
        // Using VIEW instead of complex JOIN
        String query = "SELECT * FROM v_service_details ORDER BY service_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                ServiceRecord sr = new ServiceRecord(
                        rs.getInt("service_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("service_date").toLocalDate(),
                        rs.getString("service_type"),
                        rs.getString("description"),
                        rs.getInt("cost")
                );
                sr.setVehicleInfo(rs.getString("vehicle_name"));
                records.add(sr);
            }
        }
        return records;
    }

    public static boolean addServiceRecord(int vehicleId, LocalDate serviceDate, String serviceType, String description, int cost) throws SQLException {
        // Using FUNCTION with validation
        String query = "SELECT fn_add_service_record(?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, vehicleId);
            stmt.setDate(2, Date.valueOf(serviceDate));
            stmt.setString(3, serviceType);
            stmt.setString(4, description);
            stmt.setInt(5, cost);

            ResultSet rs = stmt.executeQuery();
            return rs.next(); // Returns true if service was created
        }
    }

    public static boolean deleteServiceRecord(int serviceId) throws SQLException {
        String query = "DELETE FROM servicerecord WHERE service_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, serviceId);
            return stmt.executeUpdate() > 0;
        }
    }

    // Get total service cost for a vehicle (Using FUNCTION)
    public static int getTotalServiceCost(int vehicleId) throws SQLException {
        String query = "SELECT fn_get_total_service_cost(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, vehicleId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    // Get service count for a vehicle (Using FUNCTION)
    public static int getServiceCount(int vehicleId) throws SQLException {
        String query = "SELECT fn_get_vehicle_service_count(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, vehicleId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    // Get vehicles needing service (Using FUNCTION)
    public static ObservableList<Vehicle> getVehiclesNeedingService() throws SQLException {
        ObservableList<Vehicle> vehicles = FXCollections.observableArrayList();
        String query = "SELECT * FROM fn_get_vehicles_needing_service()";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Vehicle v = new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getInt("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        null, // year not in this view
                        null
                );
                v.setOwnerName(rs.getString("owner_name"));
                vehicles.add(v);
            }
        }
        return vehicles;
    }

    // ========== REPORTS (Using Views) ==========

    public static ObservableList<Object[]> getVehicleServiceSummary() throws SQLException {
        ObservableList<Object[]> summary = FXCollections.observableArrayList();
        // Using VIEW instead of complex GROUP BY query
        String query = "SELECT registration_number, make, model, total_services, total_cost FROM v_vehicle_service_summary";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                summary.add(new Object[]{
                        rs.getInt("registration_number"),
                        rs.getString("make") + " " + rs.getString("model"),
                        rs.getInt("total_services"),
                        rs.getInt("total_cost")
                });
            }
        }
        return summary;
    }

    public static ObservableList<ServiceRecord> getRecentServices() throws SQLException {
        ObservableList<ServiceRecord> records = FXCollections.observableArrayList();
        // Using VIEW for recent services
        String query = "SELECT * FROM v_recent_services";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                ServiceRecord sr = new ServiceRecord(
                        rs.getInt("service_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("service_date").toLocalDate(),
                        rs.getString("service_type"),
                        rs.getString("description"),
                        rs.getInt("cost")
                );
                sr.setVehicleInfo(rs.getString("vehicle_name"));
                records.add(sr);
            }
        }
        return records;
    }
}