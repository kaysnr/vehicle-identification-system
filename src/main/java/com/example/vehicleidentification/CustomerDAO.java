package com.example.vehicleidentification;

import java.sql.*;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CustomerDAO {

    // Get customer_id from logged-in user's email
    public static int getCustomerIdByEmail(String email) throws SQLException {
        String query = "SELECT fn_get_customer_id_by_email(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    // Get vehicles owned by customer
    public static ObservableList<Vehicle> getCustomerVehicles(int customerId) throws SQLException {
        ObservableList<Vehicle> vehicles = FXCollections.observableArrayList();
        String query = "SELECT vehicle_id, registration_number, make, model, year FROM v_customer_vehicles WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                vehicles.add(new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getInt("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getDate("year") != null ? rs.getDate("year").toLocalDate() : null,
                        customerId
                ));
            }
        }
        return vehicles;
    }

    // Get customer's queries
    public static ObservableList<CustomerQuery> getCustomerQueries(int customerId) throws SQLException {
        ObservableList<CustomerQuery> queries = FXCollections.observableArrayList();
        String query = "SELECT * FROM v_customer_queries WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                queries.add(new CustomerQuery(
                        rs.getInt("query_id"),
                        rs.getInt("customer_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("vehicle_name"),
                        rs.getDate("query_date").toLocalDate(),
                        rs.getString("query_text"),
                        rs.getString("response_text"),
                        rs.getString("status")
                ));
            }
        }
        return queries;
    }

    // Submit new query using function
    public static boolean submitQuery(int customerId, int vehicleId, String queryText) throws SQLException {
        String query = "SELECT fn_submit_customer_query(?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, customerId);
            stmt.setInt(2, vehicleId);
            stmt.setString(3, queryText);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }
}