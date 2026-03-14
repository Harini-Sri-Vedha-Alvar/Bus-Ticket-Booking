package com.ticketsystem.service;

import com.ticketsystem.db.DatabaseManager;
import com.ticketsystem.model.FoodItem;
import com.ticketsystem.model.FoodVendor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FoodService {

    private final DatabaseManager db;

    public FoodService(DatabaseManager db) {
        this.db = db;
    }

    public FoodVendor addVendor(String vendorName, String stopId, String cuisineType) {
        String id = db.nextId("vendor", "V");
        String sql = "INSERT INTO food_vendors VALUES (?,?,?,?,TRUE)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, vendorName);
            ps.setString(3, stopId); ps.setString(4, cuisineType);
            ps.executeUpdate();
            return new FoodVendor(id, vendorName, stopId, cuisineType, true);
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean toggleVendorStatus(String vendorId) {
        String sql = "UPDATE food_vendors SET is_open = NOT is_open WHERE vendor_id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vendorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean updateVendor(String vendorId, String vendorName, String cuisineType) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("UPDATE food_vendors SET ");
        if (vendorName != null && !vendorName.isEmpty()) { sql.append("vendor_name=?,");  params.add(vendorName); }
        if (cuisineType != null && !cuisineType.isEmpty()){ sql.append("cuisine_type=?,"); params.add(cuisineType); }
        if (params.isEmpty()) return false;
        sql.deleteCharAt(sql.length() - 1);
        sql.append(" WHERE vendor_id=?");
        params.add(vendorId);
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public FoodItem addMenuItem(String vendorId, String itemName, String description,
                                double price, String category) {
        String id = db.nextId("item", "I");
        String sql = "INSERT INTO food_items VALUES (?,?,?,?,?,?,TRUE)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, vendorId); ps.setString(3, itemName);
            ps.setString(4, description); ps.setDouble(5, price); ps.setString(6, category);
            ps.executeUpdate();
            return new FoodItem(id, vendorId, itemName, description, price, category, true);
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean updateMenuItem(String itemId, String itemName, String description,
                                  double price, String category) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("UPDATE food_items SET ");
        if (itemName != null && !itemName.isEmpty())       { sql.append("item_name=?,");    params.add(itemName); }
        if (description != null && !description.isEmpty()) { sql.append("description=?,");  params.add(description); }
        if (price > 0)                                     { sql.append("price=?,");         params.add(price); }
        if (category != null && !category.isEmpty())       { sql.append("category=?,");      params.add(category); }
        if (params.isEmpty()) return false;
        sql.deleteCharAt(sql.length() - 1);
        sql.append(" WHERE item_id=?");
        params.add(itemId);
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean toggleItemAvailability(String itemId) {
        String sql = "UPDATE food_items SET is_available = NOT is_available WHERE item_id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public FoodVendor getVendorById(String id) {
        String sql = "SELECT * FROM food_vendors WHERE vendor_id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                FoodVendor v = mapVendor(rs);
                loadMenuItems(conn, v);
                return v;
            }
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return null;
    }

    public List<FoodVendor> getAllVendors() {
        List<FoodVendor> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM food_vendors ORDER BY vendor_id")) {
            while (rs.next()) {
                FoodVendor v = mapVendor(rs);
                loadMenuItems(conn, v);
                list.add(v);
            }
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return list;
    }

    public List<FoodVendor> getVendorsByStop(String stopId) {
        List<FoodVendor> list = new ArrayList<>();
        String sql = "SELECT * FROM food_vendors WHERE stop_id=? ORDER BY vendor_id";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stopId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                FoodVendor v = mapVendor(rs);
                loadMenuItems(conn, v);
                list.add(v);
            }
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return list;
    }

    private void loadMenuItems(Connection conn, FoodVendor vendor) throws SQLException {
        String sql = "SELECT * FROM food_items WHERE vendor_id=? ORDER BY item_id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vendor.getVendorId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                vendor.addMenuItem(new FoodItem(
                        rs.getString("item_id"), rs.getString("vendor_id"),
                        rs.getString("item_name"), rs.getString("description"),
                        rs.getDouble("price"), rs.getString("category"),
                        rs.getBoolean("is_available")));
            }
        }
    }

    private FoodVendor mapVendor(ResultSet rs) throws SQLException {
        return new FoodVendor(rs.getString("vendor_id"), rs.getString("vendor_name"),
                rs.getString("stop_id"), rs.getString("cuisine_type"),
                rs.getBoolean("is_open"));
    }
}
