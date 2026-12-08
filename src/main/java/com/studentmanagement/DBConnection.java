
package com.studentmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Database URL
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/student_management";

    public static Connection getConnection() throws SQLException {

        // Read credentials from environment variables
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        // Use default URL if DB_URL is not configured
        if (url == null || url.isBlank()) {
            url = DEFAULT_URL;
        }

        // Check database credentials
        if (user == null || user.isBlank()) {
            throw new SQLException(
                    "DB_USER environment variable is not configured!"
            );
        }

        if (password == null || password.isBlank()) {
            throw new SQLException(
                    "DB_PASSWORD environment variable is not configured!"
            );
        }

        try {
            Connection con = DriverManager.getConnection(
                    url, user, password
            );

            System.out.println("Database Connected Successfully!");

            return con;

        } catch (SQLException e) {

            System.err.println("Database Connection Failed!");
            throw e;
        }
    }

    // Test database connection
    public static void main(String[] args) {

        try (Connection con = getConnection()) {

            System.out.println("Database Test Successful!");

        } catch (SQLException e) {

            System.err.println("Database Test Failed!");
            System.err.println(e.getMessage());
        }
    }
}
