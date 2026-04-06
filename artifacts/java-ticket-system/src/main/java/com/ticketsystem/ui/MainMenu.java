package com.ticketsystem.ui;

import com.ticketsystem.db.DatabaseManager;
import com.ticketsystem.model.User;
import com.ticketsystem.service.UserService;

import static com.ticketsystem.util.ConsoleUtils.*;

public class MainMenu {

    private final DatabaseManager db;
    private final UserService userService;

    public MainMenu(DatabaseManager db) {
        this.db = db;
        this.userService = new UserService(db);
    }

    public void start() {
        printHeader("BUS TICKET BOOKING SYSTEM");
        System.out.println(CYAN + "       with Food Delivery at Bus Stops" + RESET);
        System.out.println(CYAN + "           Powered by MySQL + JDBC" + RESET);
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
                    printInfo("Thank you for using the Bus Ticket Booking System. Goodbye!");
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

        if (!user.isVerified()) {
            printError("Account not verified. Please complete OTP verification during registration.");
            pause();
            return;
        }

        printSuccess("Welcome back, " + user.getName() + "!");

        if ("ADMIN".equals(user.getRole())) {
            new AdminMenu(db, user).show();
        } else {
            new UserMenu(db, user).show();
        }
    }

    private void register() {
        printHeader("USER REGISTRATION");
        String username = prompt("Choose Username");
        if (username.isEmpty()) { printError("Username cannot be empty."); pause(); return; }

        String password = promptPassword("Choose Password");
        if (password.isEmpty()) { printError("Password cannot be empty."); pause(); return; }
        String confirm  = promptPassword("Confirm Password");
        if (!password.equals(confirm)) { printError("Passwords do not match."); pause(); return; }

        String name  = prompt("Full Name");
        String email = prompt("Email Address");
        String phone = prompt("Phone Number (10 digits)");

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            printError("All fields are required.");
            pause();
            return;
        }

        User user = userService.register(username, password, name, email, phone);
        if (user == null) {
            printError("Username '" + username + "' is already taken. Please choose another.");
        } else {
            printSuccess("Registration successful! Your User ID: " + user.getUserId());
            System.out.println();
            printDivider();
            System.out.println(YELLOW + BOLD + "  OTP VERIFICATION (Demo Console)" + RESET);
            System.out.println(CYAN + "  Your OTP: " + BOLD + user.getOtp() + RESET);
            System.out.println(YELLOW + "  (In production, this would be sent to your email & SMS)" + RESET);
            printDivider();
            System.out.println();

            // OTP Verification
            String enteredOTP = prompt("Enter 6-digit OTP");
            if (userService.verifyOTP(user.getUserId(), enteredOTP)) {
                printSuccess("OTP verified! Registration completed.");
                printInfo("You can now login with your credentials.");
            } else {
                printError("Invalid OTP. Please try registering again.");
            }
        }
        pause();
    }
}
