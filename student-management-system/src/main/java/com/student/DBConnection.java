/**
 * Utility class that provides a PostgreSQL JDBC connection.
 *
 * HOW TO CONFIGURE:
 *   1. Replace "your_password" with your actual PostgreSQL password.
 *   2. Change the port (5432) if your PostgreSQL instance uses a different port.
 *   3. Change the database name "studentdb" if you used a different name.
 */
package com.student;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String HOST = "db.iokfqqkhgeddusewwqda.supabase.co";
    private static final String PORT = "5432";
    private static final String DATABASE = "postgres";
    private static final String USER = "postgres";
    private static final String PASSWORD = "YOUR_ACTUAL_PASSWORD";

    private static final String URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DATABASE;

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("org.postgresql.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("🚀 Connected to Supabase Cloud Database successfully!");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ PostgreSQL Driver missing!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Connection failed! Check password or network.");
            e.printStackTrace();
        }
        return conn;
    }
}