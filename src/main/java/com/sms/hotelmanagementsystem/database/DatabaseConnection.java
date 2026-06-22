package com.sms.hotelmanagementsystem.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/hotel_management";
    private static final String USER     = "root";
    private static final String PASSWORD = ""; // XAMPP default is empty password

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean testConnection() {
        try {
            getConnection();
            System.out.println("✅ Database connected successfully!");
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Database connection failed: " + e.getMessage());
            return false;
        }
    }
}