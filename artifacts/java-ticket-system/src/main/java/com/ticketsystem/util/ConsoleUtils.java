package com.ticketsystem.util;

import java.util.Scanner;

public class ConsoleUtils {

    public static final String RESET  = "\u001B[0m";
    public static final String RED    = "\u001B[31m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE   = "\u001B[34m";
    public static final String CYAN   = "\u001B[36m";
    public static final String BOLD   = "\u001B[1m";
    public static final String WHITE  = "\u001B[37m";

    private static final Scanner scanner = new Scanner(System.in);

    public static void printHeader(String title) {
        int width = 60;
        String line = "=".repeat(width);
        System.out.println(CYAN + BOLD + line + RESET);
        int padding = (width - title.length()) / 2;
        System.out.println(CYAN + BOLD + " ".repeat(padding) + title + RESET);
        System.out.println(CYAN + BOLD + line + RESET);
    }

    public static void printSection(String title) {
        System.out.println(YELLOW + BOLD + "\n--- " + title + " ---" + RESET);
    }

    public static void printSuccess(String message) {
        System.out.println(GREEN + "[SUCCESS] " + message + RESET);
    }

    public static void printError(String message) {
        System.out.println(RED + "[ERROR] " + message + RESET);
    }

    public static void printInfo(String message) {
        System.out.println(BLUE + "[INFO] " + message + RESET);
    }

    public static void printWarning(String message) {
        System.out.println(YELLOW + "[WARNING] " + message + RESET);
    }

    public static void printDivider() {
        System.out.println(CYAN + "-".repeat(60) + RESET);
    }

    public static void printMenuItem(int number, String label) {
        System.out.printf(WHITE + "  [%d] %s%n" + RESET, number, label);
    }

    public static void printMenuItemStr(String key, String label) {
        System.out.printf(WHITE + "  [%s] %s%n" + RESET, key, label);
    }

    public static String prompt(String label) {
        System.out.print(BOLD + label + ": " + RESET);
        return scanner.nextLine().trim();
    }

    public static String promptPassword(String label) {
        System.out.print(BOLD + label + ": " + RESET);
        if (System.console() != null) {
            char[] pw = System.console().readPassword();
            return new String(pw);
        }
        return scanner.nextLine().trim();
    }

    public static int promptInt(String label) {
        while (true) {
            System.out.print(BOLD + label + ": " + RESET);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printError("Please enter a valid number.");
            }
        }
    }

    public static double promptDouble(String label) {
        while (true) {
            System.out.print(BOLD + label + ": " + RESET);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                printError("Please enter a valid number.");
            }
        }
    }

    public static boolean confirm(String message) {
        System.out.print(YELLOW + message + " (y/n): " + RESET);
        String input = scanner.nextLine().trim().toLowerCase();
        return input.equals("y") || input.equals("yes");
    }

    public static void pause() {
        System.out.print(BOLD + "\nPress Enter to continue..." + RESET);
        scanner.nextLine();
    }

    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void printReceipt(String content) {
        System.out.println(CYAN + "=".repeat(60) + RESET);
        System.out.println(content);
        System.out.println(CYAN + "=".repeat(60) + RESET);
    }

    public static Scanner getScanner() {
        return scanner;
    }
}
