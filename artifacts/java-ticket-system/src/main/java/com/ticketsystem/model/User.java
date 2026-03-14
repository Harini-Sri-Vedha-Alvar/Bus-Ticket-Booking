package com.ticketsystem.model;

public class User {
    private String userId;
    private String username;
    private String password;
    private String name;
    private String email;
    private String phone;
    private String role;

    public User(String userId, String username, String password,
                String name, String email, String phone, String role) {
        this.userId = userId; this.username = username; this.password = password;
        this.name = name; this.email = email; this.phone = phone; this.role = role;
    }

    public String getUserId()   { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public void setPassword(String p) { password = p; }
    public String getName()     { return name; }
    public void setName(String n) { name = n; }
    public String getEmail()    { return email; }
    public void setEmail(String e) { email = e; }
    public String getPhone()    { return phone; }
    public void setPhone(String p) { phone = p; }
    public String getRole()     { return role; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - %s | %s", userId, username, role, name, email);
    }
}
