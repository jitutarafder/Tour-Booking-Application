package com.example.travel_app.services;

import org.mindrot.jbcrypt.BCrypt;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DatabaseService {
    private static final Properties properties = new Properties();

    // Load database configuration from config.properties file
    static {
        try (InputStream input = DatabaseService.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                System.err.println("FATAL: config.properties file not found in resources.");
                System.exit(1);
            }
            properties.load(input);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static final String DB_URL = properties.getProperty("db.url");
    private static final String USER = properties.getProperty("db.user");
    private static final String PASS = properties.getProperty("db.pass");

    /**
     * Initializes the database on application startup.
     * It creates tables if they don't exist and ensures a default admin user.
     */
    public static void initializeDatabase() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            try (Connection conn = getConnection()) {
                createTables(conn);
                if (!userExists("admin", conn)) {
                    createUser("admin", "admin123", "admin@travel.com", "admin", conn);
                }
            }
        } catch (Exception e) {
            System.err.println("Database initialization failed:");
            e.printStackTrace();
        }
    }

    /**
     * Returns a new connection to the database.
     * @return A new SQL Connection.
     * @throws SQLException if a database access error occurs.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    /**
     * Private helper method to create necessary tables if they do not exist.
     * @param conn The database connection.
     * @throws SQLException if a database access error occurs.
     */
    private static void createTables(Connection conn) throws SQLException {
        String createUsersTable = "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='users' AND xtype='U') " +
                "CREATE TABLE users (" +
                "id INT IDENTITY(1,1) PRIMARY KEY," +
                "username NVARCHAR(50) UNIQUE NOT NULL," +
                "password NVARCHAR(100) NOT NULL," + // Increased length for BCrypt hash
                "email NVARCHAR(100) NOT NULL," +
                "role NVARCHAR(20) NOT NULL CHECK (role IN ('admin', 'user')))";

        String createPackagesTable = "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='packages' AND xtype='U') " +
                "CREATE TABLE packages (" +
                "id INT IDENTITY(1,1) PRIMARY KEY," +
                "name NVARCHAR(100) NOT NULL," +
                "description NVARCHAR(MAX)," +
                "destination NVARCHAR(100) NOT NULL," +
                "price DECIMAL(10,2) NOT NULL," +
                "start_date DATE NOT NULL," +
                "end_date DATE NOT NULL," +
                "available_slots INT NOT NULL)";

        String createBookingsTable = "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='bookings' AND xtype='U') " +
                "CREATE TABLE bookings (" +
                "id INT IDENTITY(1,1) PRIMARY KEY," +
                "user_id INT NOT NULL," +
                "package_id INT NOT NULL," +
                "booking_date DATE NOT NULL," +
                "number_of_people INT NOT NULL," +
                "total_price DECIMAL(10,2) NOT NULL," +
                "status NVARCHAR(20) NOT NULL CHECK (status IN ('confirmed', 'cancelled', 'completed'))," +
                "CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                "CONSTRAINT fk_package FOREIGN KEY (package_id) REFERENCES packages(id) ON DELETE CASCADE)"; // Added ON DELETE CASCADE for packages

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createPackagesTable);
            stmt.execute(createBookingsTable);
        }
    }

    /**
     * Private helper to check if a user already exists in the database.
     * @param username The username to check.
     * @param conn The database connection.
     * @return true if the user exists, false otherwise.
     * @throws SQLException if a database access error occurs.
     */
    private static boolean userExists(String username, Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Private helper to create a new user. Hashes the password using BCrypt.
     * @param username The username.
     * @param password The plain-text password.
     * @param email The user's email.
     * @param role The user's role ('admin' or 'user').
     * @param conn The database connection.
     * @throws SQLException if a database access error occurs.
     */
    private static void createUser(String username, String password, String email, String role, Connection conn) throws SQLException {
        String sql = "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Hash the password before storing
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, email);
            pstmt.setString(4, role);
            pstmt.executeUpdate();
        }
    }
}