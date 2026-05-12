package com.example.vehicleidentification;

import java.sql.*;

public class AuthDAO {
    public static User authenticate(String email, String password, String requestedRole) throws SQLException {
        // Include is_blocked in the query
        String query = "SELECT user_id, email, role, full_name, is_blocked FROM users WHERE email = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Check if user is blocked
                if (rs.getBoolean("is_blocked")) {
                    return null; // Blocked users cannot login
                }

                String dbRole = rs.getString("role");
                if (!dbRole.equalsIgnoreCase(requestedRole)) {
                    return null;
                }

                return new User(
                        rs.getInt("user_id"),
                        rs.getString("email"),
                        dbRole,
                        rs.getString("full_name"),
                        rs.getBoolean("is_blocked")
                );
            }
            return null;
        }
    }
}