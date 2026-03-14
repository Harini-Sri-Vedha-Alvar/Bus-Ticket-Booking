package com.ticketsystem.ui;

import com.ticketsystem.data.DataStore;
import com.ticketsystem.model.User;
import com.ticketsystem.service.UserService;

import static com.ticketsystem.util.ConsoleUtils.*;

public class MainMenu {
    private final DataStore dataStore;
    private final UserService userService;

    public MainMenu() {
        this.dataStore = new DataStore();
        this.userService = new UserService(dataStore);
    }

    public void start() {
        printHeader("BUS TICKET BOOKING SYSTEM");
        System.out.println(CYAN + "     with Food Delivery at Bus Stops" + RESET);
        printDivider();

        while (true) {
            printHeader("MAIN MENU");
            printMenuItem(1, "Login");
            printMenuItem(2, "Register (New User)");
            printMenuItem(0, "Exit");
            printDivider();

            switch (prompt("Select option")) {
                case "1" -> login();
                case "2" -> register();
                case "0" -> {
                    printInfo("Thank you for using Bus Ticket Booking System. Goodbye!");
                    System.exit(0);
                }
                default -> printError("Invalid option. Please try again.");
            }
        }
    }

    private void login() {
        printHeader("LOGIN");
        String username = prompt("Username");
        String password = promptPassword("Password");

        User user = userService.login(username, password);
        if (user == null) {
            printError("Invalid username or password.");
            pause();
            return;
        }

        printSuccess("Login successful! Welcome, " + user.getName());

        if (user.getRole().equals("ADMIN")) {
            new AdminMenu(dataStore, user).show();
        } else {
            new UserMenu(dataStore, user).show();
        }
    }

    private void register() {
        printHeader("USER REGISTRATION");
        String username = prompt("Choose Username");
        if (username.isEmpty()) { printError("Username cannot be empty."); pause(); return; }

        String password = promptPassword("Choose Password");
        String confirm = promptPassword("Confirm Password");
        if (!password.equals(confirm)) {
            printError("Passwords do not match.");
            pause();
            return;
        }

        String name = prompt("Full Name");
        String email = prompt("Email Address");
        String phone = prompt("Phone Number");

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            printError("All fields are required.");
            pause();
            return;
        }

        User user = userService.register(username, password, name, email, phone);
        if (user == null) {
            printError("Username already taken. Please choose a different username.");
        } else {
            printSuccess("Registration successful! User ID: " + user.getUserId());
            printInfo("You can now login with your credentials.");
        }
        pause();
    }
}
