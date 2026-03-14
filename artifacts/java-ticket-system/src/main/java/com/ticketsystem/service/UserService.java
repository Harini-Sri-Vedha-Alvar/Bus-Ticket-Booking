package com.ticketsystem.service;

import com.ticketsystem.data.DataStore;
import com.ticketsystem.model.User;
import com.ticketsystem.util.IdGenerator;

import java.util.Collection;

public class UserService {
    private final DataStore dataStore;

    public UserService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public User login(String username, String password) {
        User user = dataStore.getUserByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public User register(String username, String password, String name,
                         String email, String phone) {
        if (dataStore.getUserByUsername(username) != null) {
            return null; // username already taken
        }
        User user = new User(IdGenerator.nextUserId(), username, password,
                name, email, phone, "USER");
        dataStore.addUser(user);
        return user;
    }

    public boolean updateProfile(String userId, String name, String email,
                                 String phone, String newPassword) {
        User user = dataStore.getUserById(userId);
        if (user == null) return false;
        if (name != null && !name.isEmpty()) user.setName(name);
        if (email != null && !email.isEmpty()) user.setEmail(email);
        if (phone != null && !phone.isEmpty()) user.setPhone(phone);
        if (newPassword != null && !newPassword.isEmpty()) user.setPassword(newPassword);
        dataStore.addUser(user);
        return true;
    }

    public Collection<User> getAllUsers() {
        return dataStore.getAllUsers();
    }

    public User getUserById(String id) {
        return dataStore.getUserById(id);
    }
}
