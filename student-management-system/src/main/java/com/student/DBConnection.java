package com.student;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Utility class that provides a PostgreSQL JDBC connection.
 *
 * HOW TO CONFIGURE:
 *   1. Replace "your_password" with your actual PostgreSQL password.
 *   2. Change the port (5432) if your PostgreSQL instance uses a different port.
 *   3. Change the database name "studentdb" if you used a different name.
 */
public class DBConnection {

    private static final String URL      = "jdbc:postgresql://localhost:5432/studentdb";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "your_password"; // <-- change this

    public static Connection connect() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to PostgreSQL successfully.");
            return conn;
        } catch (Exception e) {
            System.err.println("Connection failed: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
