package com.example.vehicleidentification;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Database configuration
    private static final String URL = "jdbc:postgresql://localhost:5432/Vehicle_Identification_System";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "123456";

    private static Connection connection = null;

    // Private constructor to prevent instantiation
    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Load PostgreSQL JDBC driver
                Class.forName("org.postgresql.Driver");

                // Establish connection
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("Connected to PostgreSQL database successfully!");

            } catch (ClassNotFoundException e) {
                System.err.println("❌ PostgreSQL JDBC driver not found!");
                e.printStackTrace();
                throw new SQLException("PostgreSQL driver not found", e);
            }
        }
        return connection;
    }

    /**
     * Close database connection
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("✅ Database connection closed.");
            } catch (SQLException e) {
                System.err.println("❌ Error closing connection!");
                e.printStackTrace();
            }
        }
    }

    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ Database connection test: SUCCESS");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Database connection test: FAILED");
            e.printStackTrace();
        }
        return false;
    }
}