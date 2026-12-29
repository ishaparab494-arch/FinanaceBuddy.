

/**
DBConnection
 * -------------------------------------------------------------
 * This is the ONLY class that knows the database URL, username,
 * and password. Every DAO class asks THIS class for a connection
 * instead of connecting to MySQL directly.
 * -------------------------------------------------------------
 
 * Why do it this way?
 * If we ever change the database name, host, or password, we only
 * edit it here — not in every DAO file. This is basic separation
 * of concerns (a good habit for real-world Java projects too).
 * -------------------------------------------------------------
 */
package financebuddy.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // --- Change these three values to match your local MySQL setup ---
    private static final String URL =
            "jdbc:mysql://localhost:3306/finance_buddy?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "isha";

    // Explicitly load the MySQL JDBC Driver into JVM memory
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Ensure the JAR file is added to your classpath.");
            e.printStackTrace();
        }
    }

    /**
     * Opens and returns a new connection to the finance_buddy database.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}