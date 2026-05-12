package com.example.vehicleidentification;

import java.sql.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class AdminDAO {

    public static ObservableList<User> getAllUsers() throws SQLException {
        ObservableList<User> users = FXCollections.observableArrayList();
        String query = "SELECT user_id, email, role, full_name, is_blocked FROM users WHERE role != 'admin' ORDER BY user_id";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                users.add(new User(
                        rs.getInt("user_id"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("full_name"),
                        rs.getBoolean("is_blocked")
                ));
            }
        }
        return users;
    }

    public static boolean addUser(String email, String password, String role, String fullName) throws SQLException {
        String query = "INSERT INTO users (email, password, role, full_name, is_blocked) VALUES (?, ?, CAST(? AS user_role), ?, FALSE)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, email);
            stmt.setString(2, password);
            stmt.setString(3, role);
            stmt.setString(4, fullName);

            return stmt.executeUpdate() > 0;
        }
    }

    // NEW: Block user
    public static boolean blockUser(int userId) throws SQLException {
        String query = "UPDATE users SET is_blocked = TRUE WHERE user_id = ? AND role != 'admin'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    // NEW: Unblock user
    public static boolean unblockUser(int userId) throws SQLException {
        String query = "UPDATE users SET is_blocked = FALSE WHERE user_id = ? AND role != 'admin'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }
}