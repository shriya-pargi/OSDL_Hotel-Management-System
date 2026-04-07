package com.ocenia.hotel.repository;

import com.ocenia.hotel.util.Logger;

import java.sql.*;

/**
 * SQLite-based persistence layer (secondary to serialization).
 * Ensures data survives across sessions even if .dat files are lost.
 */
public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection conn;
    private static final String DB_URL = "jdbc:sqlite:data/hotel.db";

    private DatabaseManager() {}

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public void initialize() {
        try {
            new java.io.File("data/").mkdirs();
            conn = DriverManager.getConnection(DB_URL);
            createTables();
            Logger.log("DB", "SQLite database initialized.");
        } catch (SQLException e) {
            Logger.log("DB ERROR", "Failed to initialize DB: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        String rooms = """
            CREATE TABLE IF NOT EXISTS rooms (
                room_number TEXT PRIMARY KEY,
                room_type TEXT,
                base_price REAL,
                status TEXT
            )""";
        String customers = """
            CREATE TABLE IF NOT EXISTS customers (
                id TEXT PRIMARY KEY,
                name TEXT,
                phone TEXT,
                room_number TEXT,
                check_in TEXT,
                stay_days INTEGER
            )""";
        String bills = """
            CREATE TABLE IF NOT EXISTS bills (
                bill_id TEXT PRIMARY KEY,
                customer_id TEXT,
                room_number TEXT,
                room_charges REAL,
                service_charges REAL,
                total_amount REAL,
                generated_at TEXT
            )""";
        try (Statement st = conn.createStatement()) {
            st.execute(rooms);
            st.execute(customers);
            st.execute(bills);
        }
    }

    public void upsertRoom(String num, String type, double price, String status) {
        if (conn == null) return;
        String sql = "INSERT OR REPLACE INTO rooms VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, num);
            ps.setString(2, type);
            ps.setDouble(3, price);
            ps.setString(4, status);
            ps.executeUpdate();
        } catch (SQLException e) {
            Logger.log("DB ERROR", "upsertRoom: " + e.getMessage());
        }
    }

    public void deleteRoom(String roomNumber) {
        if (conn == null) return;
        String sql = "DELETE FROM rooms WHERE room_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            Logger.log("DB ERROR", "deleteRoom: " + e.getMessage());
        }
    }

    public void upsertCustomer(String id, String name, String phone,
                               String room, String checkIn, int days) {
        if (conn == null) return;
        String sql = "INSERT OR REPLACE INTO customers VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, name);
            ps.setString(3, phone);
            ps.setString(4, room);
            ps.setString(5, checkIn);
            ps.setInt(6, days);
            ps.executeUpdate();
        } catch (SQLException e) {
            Logger.log("DB ERROR", "upsertCustomer: " + e.getMessage());
        }
    }

    public void deleteCustomer(String id) {
        if (conn == null) return;
        String sql = "DELETE FROM customers WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            Logger.log("DB ERROR", "deleteCustomer: " + e.getMessage());
        }
    }

    public void saveBillRecord(String billId, String custId, String roomNum,
                               double roomChg, double svcChg, double total,
                               String generatedAt) {
        if (conn == null) return;
        String sql = "INSERT OR REPLACE INTO bills VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, billId);
            ps.setString(2, custId);
            ps.setString(3, roomNum);
            ps.setDouble(4, roomChg);
            ps.setDouble(5, svcChg);
            ps.setDouble(6, total);
            ps.setString(7, generatedAt);
            ps.executeUpdate();
        } catch (SQLException e) {
            Logger.log("DB ERROR", "saveBillRecord: " + e.getMessage());
        }
    }

    public void close() {
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }
}
