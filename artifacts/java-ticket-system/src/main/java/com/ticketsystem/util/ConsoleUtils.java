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
        int width = 62;
        System.out.println(CYAN + BOLD + "=".repeat(width) + RESET);
        int padding = Math.max(0, (width - title.length()) / 2);
        System.out.println(CYAN + BOLD + " ".repeat(padding) + title + RESET);
        System.out.println(CYAN + BOLD + "=".repeat(width) + RESET);
    }

    public static void printSection(String title) {
        System.out.println(YELLOW + BOLD + "\n--- " + title + " ---" + RESET);
    }

    public static void printSuccess(String msg) { System.out.println(GREEN  + "[SUCCESS] " + msg + RESET); }
    public static void printError(String msg)   { System.out.println(RED    + "[ERROR]   " + msg + RESET); }
    public static void printInfo(String msg)    { System.out.println(BLUE   + "[INFO]    " + msg + RESET); }
    public static void printWarning(String msg) { System.out.println(YELLOW + "[WARNING] " + msg + RESET); }

    public static void printDivider() {
        System.out.println(CYAN + "-".repeat(62) + RESET);
    }

    public static void printMenuItem(int n, String label) {
        System.out.printf(WHITE + "  [%d] %s%n" + RESET, n, label);
    }

    public static String prompt(String label) {
        System.out.print(BOLD + "  " + label + ": " + RESET);
        return scanner.nextLine().trim();
    }

    public static String promptPassword(String label) {
        System.out.print(BOLD + "  " + label + ": " + RESET);
        if (System.console() != null) {
            char[] pw = System.console().readPassword();
            return pw == null ? "" : new String(pw);
        }
        return scanner.nextLine().trim();
    }

    public static int promptInt(String label) {
        while (true) {
            System.out.print(BOLD + "  " + label + ": " + RESET);
            try { return Integer.parseInt(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { printError("Enter a valid integer."); }
        }
    }

    public static double promptDouble(String label) {
        while (true) {
            System.out.print(BOLD + "  " + label + ": " + RESET);
            try { return Double.parseDouble(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { printError("Enter a valid number."); }
        }
    }

    public static boolean confirm(String message) {
        System.out.print(YELLOW + "  " + message + " (y/n): " + RESET);
        String input = scanner.nextLine().trim().toLowerCase();
        return input.equals("y") || input.equals("yes");
    }

    public static void pause() {
        System.out.print(BOLD + "\n  Press Enter to continue..." + RESET);
        scanner.nextLine();
    }

    public static void printReceipt(String content) {
        System.out.println(CYAN + "=".repeat(62) + RESET);
        System.out.println(content);
        System.out.println(CYAN + "=".repeat(62) + RESET);
    }
}
