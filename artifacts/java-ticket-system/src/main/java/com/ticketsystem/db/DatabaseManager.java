package com.ticketsystem.db;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DatabaseManager {

    private static DatabaseManager instance;
    private static String url;
    private static String username;
    private static String password;

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public static void configure(String host, String port, String dbName, String user, String pass) {
        url = "jdbc:mysql://" + host + ":" + port + "/" + dbName
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
                + "&createDatabaseIfNotExist=true";
        username = user;
        password = pass;
    }

    public static void configureFromProperties() {
        try (InputStream in = DatabaseManager.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new RuntimeException("db.properties not found in classpath.");
            }
            Properties props = new Properties();
            props.load(in);
            String host   = props.getProperty("db.host", "localhost");
            String port   = props.getProperty("db.port", "3306");
            String dbName = props.getProperty("db.name", "bus_ticket_system");
            String user   = props.getProperty("db.username", "root");
            String pass   = props.getProperty("db.password", "");
            configure(host, port, dbName, user, pass);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load db.properties: " + e.getMessage(), e);
        }
    }

    public Connection getConnection() throws SQLException {
        if (url == null) {
            throw new RuntimeException("DatabaseManager not configured. Call configure() first.");
        }
        return DriverManager.getConnection(url, username, password);
    }

    // ==================== SCHEMA CREATION ====================
    public void createSchema() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id VARCHAR(10) PRIMARY KEY,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL,
                    name VARCHAR(100) NOT NULL,
                    email VARCHAR(100),
                    phone VARCHAR(15),
                    role VARCHAR(10) NOT NULL DEFAULT 'USER',
                    otp VARCHAR(6),
                    is_verified BOOLEAN NOT NULL DEFAULT FALSE
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS buses (
                    bus_id VARCHAR(10) PRIMARY KEY,
                    bus_number VARCHAR(20) UNIQUE NOT NULL,
                    bus_name VARCHAR(100) NOT NULL,
                    type VARCHAR(20) NOT NULL,
                    total_seats INT NOT NULL,
                    available_seats INT NOT NULL,
                    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE'
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS stops (
                    stop_id VARCHAR(10) PRIMARY KEY,
                    stop_name VARCHAR(100) NOT NULL,
                    city VARCHAR(50) NOT NULL,
                    arrival_time VARCHAR(10)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS routes (
                    route_id VARCHAR(10) PRIMARY KEY,
                    source VARCHAR(50) NOT NULL,
                    destination VARCHAR(50) NOT NULL,
                    bus_id VARCHAR(10) NOT NULL,
                    departure_time VARCHAR(10),
                    arrival_time VARCHAR(10),
                    base_price DECIMAL(10,2) NOT NULL,
                    FOREIGN KEY (bus_id) REFERENCES buses(bus_id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS route_stops (
                    route_id VARCHAR(10),
                    stop_id VARCHAR(10),
                    stop_order INT NOT NULL,
                    PRIMARY KEY (route_id, stop_id),
                    FOREIGN KEY (route_id) REFERENCES routes(route_id),
                    FOREIGN KEY (stop_id) REFERENCES stops(stop_id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS food_vendors (
                    vendor_id VARCHAR(10) PRIMARY KEY,
                    vendor_name VARCHAR(100) NOT NULL,
                    stop_id VARCHAR(10) NOT NULL,
                    cuisine_type VARCHAR(50),
                    is_open BOOLEAN NOT NULL DEFAULT TRUE,
                    FOREIGN KEY (stop_id) REFERENCES stops(stop_id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS food_items (
                    item_id VARCHAR(10) PRIMARY KEY,
                    vendor_id VARCHAR(10) NOT NULL,
                    item_name VARCHAR(100) NOT NULL,
                    description VARCHAR(255),
                    price DECIMAL(10,2) NOT NULL,
                    category VARCHAR(20) NOT NULL,
                    is_available BOOLEAN NOT NULL DEFAULT TRUE,
                    FOREIGN KEY (vendor_id) REFERENCES food_vendors(vendor_id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS bookings (
                    booking_id VARCHAR(10) PRIMARY KEY,
                    user_id VARCHAR(10) NOT NULL,
                    route_id VARCHAR(10) NOT NULL,
                    bus_id VARCHAR(10) NOT NULL,
                    seat_number INT NOT NULL,
                    travel_date VARCHAR(12) NOT NULL,
                    ticket_price DECIMAL(10,2) NOT NULL,
                    status VARCHAR(15) NOT NULL DEFAULT 'CONFIRMED',
                    booking_time VARCHAR(20),
                    FOREIGN KEY (user_id) REFERENCES users(user_id),
                    FOREIGN KEY (route_id) REFERENCES routes(route_id),
                    FOREIGN KEY (bus_id) REFERENCES buses(bus_id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS food_orders (
                    order_id VARCHAR(10) PRIMARY KEY,
                    booking_id VARCHAR(10) NOT NULL,
                    vendor_id VARCHAR(10) NOT NULL,
                    stop_id VARCHAR(10) NOT NULL,
                    total_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
                    status VARCHAR(15) NOT NULL DEFAULT 'CONFIRMED',
                    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id),
                    FOREIGN KEY (vendor_id) REFERENCES food_vendors(vendor_id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS order_items (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    order_id VARCHAR(10) NOT NULL,
                    item_id VARCHAR(10) NOT NULL,
                    item_name VARCHAR(100) NOT NULL,
                    quantity INT NOT NULL,
                    unit_price DECIMAL(10,2) NOT NULL,
                    FOREIGN KEY (order_id) REFERENCES food_orders(order_id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS payments (
                    payment_id VARCHAR(10) PRIMARY KEY,
                    booking_id VARCHAR(10) NOT NULL,
                    payment_method VARCHAR(20) NOT NULL,
                    amount DECIMAL(10,2) NOT NULL,
                    status VARCHAR(15) NOT NULL DEFAULT 'PENDING',
                    transaction_id VARCHAR(50),
                    payment_time VARCHAR(20),
                    card_number VARCHAR(20),
                    card_holder_name VARCHAR(100),
                    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS id_counters (
                    counter_name VARCHAR(20) PRIMARY KEY,
                    counter_value INT NOT NULL
                )
            """);

            // Ensure counters exist
            String[] counters = {"user", "bus", "route", "stop", "vendor", "booking", "order", "item", "payment"};
            int[] starts = {1000, 100, 200, 300, 400, 500, 600, 700, 800};
            for (int i = 0; i < counters.length; i++) {
                stmt.executeUpdate("INSERT IGNORE INTO id_counters VALUES ('" + counters[i] + "', " + starts[i] + ")");
            }

            // Add new columns to existing tables if they don't exist
            addColumnIfNotExists(stmt, "users", "otp", "VARCHAR(6)");
            addColumnIfNotExists(stmt, "users", "is_verified", "BOOLEAN NOT NULL DEFAULT FALSE");

        } catch (SQLException e) {
            throw new RuntimeException("Schema creation failed: " + e.getMessage(), e);
        }
    }

    private static void addColumnIfNotExists(Statement stmt, String tableName, String columnName, String columnDefinition) throws SQLException {
        try {
            // Check if column exists
            ResultSet rs = stmt.executeQuery("SHOW COLUMNS FROM " + tableName + " LIKE '" + columnName + "'");
            if (!rs.next()) {
                // Column doesn't exist, add it
                stmt.executeUpdate("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnDefinition);
            }
        } catch (SQLException e) {
            // Table might not exist yet, or other error - ignore for now
            System.out.println("Note: Could not check/add column " + columnName + ": " + e.getMessage());
        }
    }

    // ==================== ID GENERATION ====================
    public String nextId(String counterName, String prefix) {
        String sql = "UPDATE id_counters SET counter_value = counter_value + 1 WHERE counter_name = ?";
        String selectSql = "SELECT counter_value FROM id_counters WHERE counter_name = ?";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement upd = conn.prepareStatement(sql);
                 PreparedStatement sel = conn.prepareStatement(selectSql)) {
                upd.setString(1, counterName);
                upd.executeUpdate();
                sel.setString(1, counterName);
                ResultSet rs = sel.executeQuery();
                if (rs.next()) {
                    int val = rs.getInt(1);
                    conn.commit();
                    return prefix + val;
                }
                conn.rollback();
                throw new RuntimeException("Counter not found: " + counterName);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("ID generation failed: " + e.getMessage(), e);
        }
    }

    public boolean isFirstRun() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
            return rs.next() && rs.getInt(1) == 0;
        } catch (SQLException e) {
            return true;
        }
    }
}
