package com.ticketsystem;

import com.ticketsystem.db.DatabaseManager;
import com.ticketsystem.db.SeedData;
import com.ticketsystem.ui.MainMenu;

import static com.ticketsystem.util.ConsoleUtils.*;

public class Main {

    public static void main(String[] args) {
        printHeader("INITIALIZING...");

        DatabaseManager db = DatabaseManager.getInstance();

        try {
            // Load MySQL connection settings from db.properties
            printInfo("Loading database configuration...");
            DatabaseManager.configureFromProperties();

            // Test connection & create schema
            printInfo("Connecting to MySQL...");
            db.createSchema();
            printSuccess("Database schema ready.");

            // Seed demo data on first run
            if (db.isFirstRun()) {
                printInfo("First run detected. Loading demo data...");
                new SeedData(db).seed();
                printSuccess("Demo data loaded.");
                System.out.println();
                System.out.println(YELLOW + BOLD + "  Default Credentials:" + RESET);
                System.out.println(CYAN + "  Admin : admin / admin123" + RESET);
                System.out.println(CYAN + "  Users : rahul / rahul123   priya / priya123" + RESET);
            }

        } catch (Exception e) {
            printError("Database connection failed!");
            System.out.println(RED + "  " + e.getMessage() + RESET);
            System.out.println();
            System.out.println(YELLOW + "  Please check src/main/resources/db.properties" + RESET);
            System.out.println(YELLOW + "  Ensure MySQL is running and credentials are correct." + RESET);
            System.out.println(YELLOW + "  Then rebuild with: mvn clean package" + RESET);
            System.exit(1);
        }

        new MainMenu(db).start();
    }
}
