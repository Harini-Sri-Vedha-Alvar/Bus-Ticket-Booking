package com.ticketsystem.service;

import com.ticketsystem.db.DatabaseManager;
import com.ticketsystem.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserService {

    private final DatabaseManager db;

    public UserService(DatabaseManager db) {
        this.db = db;
    }

    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUser(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Login failed: " + e.getMessage(), e);
        }
        return null;
    }

    public User register(String username, String password, String name,
                         String email, String phone) {
        if (getUserByUsername(username) != null) return null;
        String id = db.nextId("user", "U");
        String otp = generateOTP();
        String sql = "INSERT INTO users VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, username); ps.setString(3, password);
            ps.setString(4, name); ps.setString(5, email); ps.setString(6, phone);
            ps.setString(7, "USER"); ps.setString(8, otp); ps.setBoolean(9, false);
            ps.executeUpdate();
            return new User(id, username, password, name, email, phone, "USER", otp, false);
        } catch (SQLException e) {
            throw new RuntimeException("Registration failed: " + e.getMessage(), e);
        }
    }

    public boolean updateProfile(String userId, String name, String email,
                                 String phone, String newPassword) {
        StringBuilder sql = new StringBuilder("UPDATE users SET ");
        List<Object> params = new ArrayList<>();
        if (name != null && !name.isEmpty())        { sql.append("name=?,");      params.add(name); }
        if (email != null && !email.isEmpty())       { sql.append("email=?,");     params.add(email); }
        if (phone != null && !phone.isEmpty())       { sql.append("phone=?,");     params.add(phone); }
        if (newPassword != null && !newPassword.isEmpty()) { sql.append("password=?,"); params.add(newPassword); }
        if (params.isEmpty()) return false;
        sql.deleteCharAt(sql.length() - 1);
        sql.append(" WHERE user_id=?");
        params.add(userId);
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Update failed: " + e.getMessage(), e);
        }
    }

    public User getUserById(String id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE user_id=?")) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUser(rs);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return null;
    }

    public User getUserByUsername(String username) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE username=?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUser(rs);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return null;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users ORDER BY user_id")) {
            while (rs.next()) list.add(mapUser(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return list;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(rs.getString("user_id"), rs.getString("username"),
                rs.getString("password"), rs.getString("name"),
                rs.getString("email"), rs.getString("phone"), rs.getString("role"),
                rs.getString("otp"), rs.getBoolean("is_verified"));
    }

    public String generateOTP() {
        return String.format("%06d", (int)(Math.random() * 1000000));
    }

    public boolean verifyOTP(String userId, String enteredOTP) {
        User user = getUserById(userId);
        if (user == null || user.getOtp() == null) return false;
        if (user.getOtp().equals(enteredOTP)) {
            // Mark as verified
            try (Connection conn = db.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE users SET is_verified=TRUE, otp=NULL WHERE user_id=?")) {
                ps.setString(1, userId);
                ps.executeUpdate();
                return true;
            } catch (SQLException e) {
                throw new RuntimeException("OTP verification failed: " + e.getMessage(), e);
            }
        }
        return false;
    }
}
