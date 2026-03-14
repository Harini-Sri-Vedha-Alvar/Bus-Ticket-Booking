package com.ticketsystem.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private String username;
    private String password;
    private String name;
    private String email;
    private String phone;
    private String role; // "USER" or "ADMIN"
    private List<String> bookingIds;

    public User(String userId, String username, String password, String name,
                String email, String phone, String role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.bookingIds = new ArrayList<>();
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public List<String> getBookingIds() { return bookingIds; }
    public void addBookingId(String bookingId) { this.bookingIds.add(bookingId); }

    @Override
    public String toString() {
        return String.format("User[id=%s, username=%s, name=%s, email=%s, phone=%s, role=%s]",
                userId, username, name, email, phone, role);
    }
}
