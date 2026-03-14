package com.ticketsystem.ui;

import com.ticketsystem.data.DataStore;
import com.ticketsystem.model.*;
import com.ticketsystem.service.*;
import com.ticketsystem.util.ConsoleUtils;

import java.util.*;

import static com.ticketsystem.util.ConsoleUtils.*;

public class UserMenu {
    private final BusService busService;
    private final FoodService foodService;
    private final BookingService bookingService;
    private final UserService userService;
    private User currentUser;

    public UserMenu(DataStore dataStore, User user) {
        this.busService = new BusService(dataStore);
        this.foodService = new FoodService(dataStore);
        this.bookingService = new BookingService(dataStore);
        this.userService = new UserService(dataStore);
        this.currentUser = user;
    }

    public void show() {
        while (true) {
            printHeader("USER DASHBOARD");
            System.out.println(GREEN + "  Welcome, " + currentUser.getName() + RESET);
            printDivider();
            printMenuItem(1, "Search & Book Tickets");
            printMenuItem(2, "My Bookings");
            printMenuItem(3, "Order Food at Bus Stop");
            printMenuItem(4, "View Food Vendors at Stops");
            printMenuItem(5, "Cancel Booking");
            printMenuItem(6, "My Profile");
            printMenuItem(0, "Logout");
            printDivider();

            switch (prompt("Select option")) {
                case "1" -> searchAndBook();
                case "2" -> myBookings();
                case "3" -> orderFood();
                case "4" -> viewFoodVendors();
                case "5" -> cancelBooking();
                case "6" -> myProfile();
                case "0" -> { printInfo("Logging out..."); return; }
                default -> printError("Invalid option.");
            }
        }
    }

    // ===================== SEARCH & BOOK =====================
    private void searchAndBook() {
        printHeader("SEARCH & BOOK TICKETS");
        String source = prompt("From (City)");
        String dest = prompt("To (City)");
        String date = prompt("Travel Date (DD-MM-YYYY)");

        List<Route> routes = busService.searchRoutes(source, dest);
        if (routes.isEmpty()) {
            printError("No routes found for " + source + " -> " + dest);
            pause();
            return;
        }

        printSection("AVAILABLE ROUTES");
        System.out.printf("  %-6s %-15s %-15s %-7s %-7s %-10s %-6s%n",
                "ID", "Source", "Dest", "Dep", "Arr", "Price", "Seats");
        printDivider();
        for (Route r : routes) {
            Bus bus = busService.getBusById(r.getBusId());
            String busType = bus != null ? bus.getType() : "?";
            int avail = bus != null ? bus.getAvailableSeats() : 0;
            System.out.printf("  %-6s %-15s %-15s %-7s %-7s Rs.%-7.2f %-6d [%s]%n",
                    r.getRouteId(), r.getSource(), r.getDestination(),
                    r.getDepartureTime(), r.getArrivalTime(), r.getBasePrice(), avail, busType);
        }
        printDivider();

        String routeId = prompt("Enter Route ID to book (or 0 to cancel)");
        if (routeId.equals("0")) return;

        Route selected = routes.stream().filter(r -> r.getRouteId().equals(routeId)).findFirst().orElse(null);
        if (selected == null) { printError("Invalid Route ID."); pause(); return; }

        Bus bus = busService.getBusById(selected.getBusId());
        if (bus == null || bus.getAvailableSeats() <= 0) {
            printError("No seats available on this route.");
            pause();
            return;
        }

        // Show seat map
        showSeatMap(bus, routeId, date);

        int seat = promptInt("Choose Seat Number (1-" + bus.getTotalSeats() + ")");
        if (seat < 1 || seat > bus.getTotalSeats()) {
            printError("Invalid seat number.");
            pause();
            return;
        }

        System.out.println(BOLD + "\n  BOOKING SUMMARY" + RESET);
        printDivider();
        System.out.println("  Route     : " + selected.getSource() + " -> " + selected.getDestination());
        System.out.println("  Date      : " + date);
        System.out.println("  Bus       : " + bus.getBusName() + " (" + bus.getType() + ")");
        System.out.println("  Seat No.  : " + seat);
        System.out.printf("  Price     : Rs.%.2f%n", selected.getBasePrice());
        printDivider();

        if (!confirm("Confirm booking?")) { printInfo("Booking cancelled."); pause(); return; }

        Booking booking = bookingService.bookTicket(currentUser.getUserId(), routeId, seat, date);
        if (booking == null) {
            printError("Booking failed. Seat may already be taken.");
            pause();
            return;
        }

        printSuccess("Booking Confirmed!");
        printBookingTicket(booking, selected, bus);

        // Offer food ordering
        if (!selected.getStopIds().isEmpty()) {
            if (confirm("\nWould you like to pre-order food at a bus stop?")) {
                orderFoodForBooking(booking, selected);
            }
        }
        pause();
    }

    private void showSeatMap(Bus bus, String routeId, String date) {
        int[] booked = bookingService.getBookedSeats(routeId, date);
        Set<Integer> bookedSet = new HashSet<>();
        for (int s : booked) bookedSet.add(s);

        printSection("SEAT MAP  [O=Available  X=Booked]");
        int total = bus.getTotalSeats();
        for (int i = 1; i <= total; i++) {
            if (bookedSet.contains(i)) {
                System.out.print(RED + String.format(" X%02d", i) + RESET);
            } else {
                System.out.print(GREEN + String.format(" O%02d", i) + RESET);
            }
            if (i % 4 == 0) System.out.println();
        }
        System.out.println();
    }

    private void printBookingTicket(Booking b, Route r, Bus bus) {
        String ticket = String.format(
            "\n  ===== BUS TICKET =====\n" +
            "  Booking ID  : %s\n" +
            "  Passenger   : %s\n" +
            "  Route       : %s -> %s\n" +
            "  Date        : %s\n" +
            "  Bus         : %s (%s)\n" +
            "  Departure   : %s\n" +
            "  Arrival     : %s\n" +
            "  Seat No.    : %d\n" +
            "  Amount Paid : Rs.%.2f\n" +
            "  Status      : %s\n" +
            "  =====================",
            b.getBookingId(), currentUser.getName(),
            r.getSource(), r.getDestination(),
            b.getTravelDate(), bus.getBusName(), bus.getType(),
            r.getDepartureTime(), r.getArrivalTime(),
            b.getSeatNumber(), b.getTicketPrice(), b.getStatus());
        printReceipt(ticket);
    }

    // ===================== MY BOOKINGS =====================
    private void myBookings() {
        printHeader("MY BOOKINGS");
        List<Booking> bookings = bookingService.getUserBookings(currentUser.getUserId());
        if (bookings.isEmpty()) { printWarning("No bookings found."); pause(); return; }

        System.out.printf("  %-8s %-7s %-5s %-12s %-10s %-9s %-9s%n",
                "BookID", "Route", "Seat", "Date", "Ticket", "Food", "Status");
        printDivider();
        for (Booking b : bookings) {
            System.out.printf("  %-8s %-7s %-5d %-12s Rs.%-7.2f Rs.%-7.2f %-9s%n",
                    b.getBookingId(), b.getRouteId(), b.getSeatNumber(),
                    b.getTravelDate(), b.getTicketPrice(), b.getTotalFoodCost(), b.getStatus());
        }

        String bookingId = prompt("\nEnter Booking ID for details (or Enter to go back)");
        if (!bookingId.isEmpty()) {
            Booking b = bookingService.getBookingById(bookingId);
            if (b != null && b.getUserId().equals(currentUser.getUserId())) {
                printBookingDetail(b);
            } else {
                printError("Booking not found.");
            }
        }
        pause();
    }

    private void printBookingDetail(Booking b) {
        Route r = busService.getRouteById(b.getRouteId());
        Bus bus = busService.getBusById(b.getBusId());
        printDivider();
        System.out.println(BOLD + "  BOOKING DETAILS" + RESET);
        System.out.println("  Booking ID   : " + b.getBookingId());
        if (r != null) System.out.println("  Route        : " + r.getSource() + " -> " + r.getDestination());
        if (bus != null) System.out.println("  Bus          : " + bus.getBusName() + " (" + bus.getType() + ")");
        System.out.println("  Seat         : " + b.getSeatNumber());
        System.out.println("  Travel Date  : " + b.getTravelDate());
        System.out.printf("  Ticket Price : Rs.%.2f%n", b.getTicketPrice());
        System.out.printf("  Food Cost    : Rs.%.2f%n", b.getTotalFoodCost());
        System.out.printf("  Grand Total  : Rs.%.2f%n", b.getGrandTotal());
        System.out.println("  Status       : " + (b.getStatus().equals("CONFIRMED") ?
                GREEN + b.getStatus() + RESET : RED + b.getStatus() + RESET));

        if (!b.getFoodOrders().isEmpty()) {
            System.out.println(YELLOW + "\n  Food Orders:" + RESET);
            for (FoodOrder fo : b.getFoodOrders()) {
                FoodVendor v = foodService.getVendorById(fo.getVendorId());
                System.out.println("  Vendor: " + (v != null ? v.getVendorName() : fo.getVendorId()));
                for (FoodOrder.OrderItem oi : fo.getItems()) {
                    System.out.println(oi);
                }
                System.out.printf("  Subtotal: Rs.%.2f%n", fo.getTotalCost());
            }
        }
    }

    // ===================== ORDER FOOD =====================
    private void orderFood() {
        printHeader("ORDER FOOD AT BUS STOP");
        List<Booking> bookings = bookingService.getUserBookings(currentUser.getUserId()).stream()
                .filter(b -> b.getStatus().equals("CONFIRMED")).toList();

        if (bookings.isEmpty()) { printWarning("No active bookings found."); pause(); return; }

        System.out.println(BOLD + "  Your Active Bookings:" + RESET);
        for (Booking b : bookings) {
            Route r = busService.getRouteById(b.getRouteId());
            String label = r != null ? r.getSource() + " -> " + r.getDestination() : b.getRouteId();
            System.out.printf("  [%s] %s | Seat %d | %s%n",
                    b.getBookingId(), label, b.getSeatNumber(), b.getTravelDate());
        }

        String bookingId = prompt("Enter Booking ID");
        Booking booking = bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
        if (booking == null) { printError("Booking not found."); pause(); return; }

        Route route = busService.getRouteById(booking.getRouteId());
        if (route == null || route.getStopIds().isEmpty()) {
            printError("No stops available for this route.");
            pause();
            return;
        }

        orderFoodForBooking(booking, route);
        pause();
    }

    private void orderFoodForBooking(Booking booking, Route route) {
        printSection("STOPS ON THIS ROUTE");
        List<Stop> stops = new ArrayList<>();
        for (String stopId : route.getStopIds()) {
            Stop stop = busService.getStopById(stopId);
            if (stop != null) {
                stops.add(stop);
                System.out.printf("  [%s] %s, %s (Est. arrival: %s) | Vendors: %d%n",
                        stop.getStopId(), stop.getStopName(), stop.getCity(),
                        stop.getArrivalTime(), stop.getVendorIds().size());
            }
        }

        String stopId = prompt("Select Stop ID (or 0 to skip)");
        if (stopId.equals("0")) return;

        Stop stop = stops.stream().filter(s -> s.getStopId().equals(stopId)).findFirst().orElse(null);
        if (stop == null) { printError("Invalid Stop ID."); return; }

        List<FoodVendor> vendors = foodService.getVendorsByStop(stopId).stream()
                .filter(FoodVendor::isOpen).toList();
        if (vendors.isEmpty()) { printWarning("No vendors available at this stop."); return; }

        printSection("VENDORS AT " + stop.getStopName());
        for (FoodVendor v : vendors) {
            System.out.printf("  [%s] %s | %s%n", v.getVendorId(), v.getVendorName(), v.getCuisineType());
        }

        String vendorId = prompt("Select Vendor ID (or 0 to skip)");
        if (vendorId.equals("0")) return;

        FoodVendor vendor = vendors.stream().filter(v -> v.getVendorId().equals(vendorId)).findFirst().orElse(null);
        if (vendor == null) { printError("Invalid Vendor ID."); return; }

        printSection("MENU: " + vendor.getVendorName());
        List<FoodItem> availItems = vendor.getMenu().stream().filter(FoodItem::isAvailable).toList();
        if (availItems.isEmpty()) { printWarning("No items available."); return; }

        System.out.printf("  %-6s %-25s %-12s %-10s%n", "ID", "Item", "Category", "Price");
        printDivider();
        for (FoodItem item : availItems) {
            System.out.printf("  %-6s %-25s %-12s Rs.%.2f%n",
                    item.getItemId(), item.getItemName(), item.getCategory(), item.getPrice());
        }

        List<FoodOrder.OrderItem> cartItems = new ArrayList<>();
        double cartTotal = 0;

        while (true) {
            String itemId = prompt("\nEnter Item ID to add (or 'done' to place order, '0' to cancel)");
            if (itemId.equalsIgnoreCase("0")) return;
            if (itemId.equalsIgnoreCase("done")) break;

            FoodItem item = availItems.stream().filter(i -> i.getItemId().equals(itemId)).findFirst().orElse(null);
            if (item == null) { printError("Item not found."); continue; }

            int qty = promptInt("Quantity");
            if (qty <= 0) { printError("Invalid quantity."); continue; }

            cartItems.add(new FoodOrder.OrderItem(item.getItemId(), item.getItemName(), qty, item.getPrice()));
            cartTotal += qty * item.getPrice();
            printSuccess("Added: " + item.getItemName() + " x" + qty + " = Rs." + String.format("%.2f", qty * item.getPrice()));
        }

        if (cartItems.isEmpty()) { printWarning("No items selected."); return; }

        printSection("ORDER SUMMARY");
        for (FoodOrder.OrderItem oi : cartItems) {
            System.out.println(oi);
        }
        System.out.printf("  Total: Rs.%.2f%n", cartTotal);

        if (!confirm("Confirm food order?")) { printInfo("Order cancelled."); return; }

        FoodOrder order = bookingService.orderFood(booking.getBookingId(), vendorId, stopId, cartItems);
        if (order != null) {
            printSuccess("Food order placed! Order ID: " + order.getOrderId());
            printInfo("Your food will be ready at " + stop.getStopName() + " (" + stop.getCity() + ")");
        } else {
            printError("Failed to place order.");
        }
    }

    // ===================== VIEW VENDORS =====================
    private void viewFoodVendors() {
        printHeader("FOOD VENDORS AT BUS STOPS");
        Collection<Stop> stops = busService.getAllStops();
        for (Stop stop : stops) {
            List<FoodVendor> vendors = foodService.getVendorsByStop(stop.getStopId());
            if (vendors.isEmpty()) continue;

            System.out.println(YELLOW + BOLD + "\n  " + stop.getStopName() + ", " + stop.getCity() +
                    " (Est. " + stop.getArrivalTime() + ")" + RESET);
            for (FoodVendor v : vendors) {
                System.out.printf("    [%s] %s | %s | %s%n",
                        v.getVendorId(), v.getVendorName(), v.getCuisineType(),
                        v.isOpen() ? GREEN + "OPEN" + RESET : RED + "CLOSED" + RESET);
                for (FoodItem item : v.getMenu()) {
                    if (item.isAvailable()) {
                        System.out.printf("      %-25s %-12s Rs.%.2f%n",
                                item.getItemName(), item.getCategory(), item.getPrice());
                    }
                }
            }
        }
        pause();
    }

    // ===================== CANCEL BOOKING =====================
    private void cancelBooking() {
        printHeader("CANCEL BOOKING");
        List<Booking> bookings = bookingService.getUserBookings(currentUser.getUserId()).stream()
                .filter(b -> b.getStatus().equals("CONFIRMED")).toList();

        if (bookings.isEmpty()) { printWarning("No active bookings to cancel."); pause(); return; }

        System.out.printf("  %-8s %-7s %-5s %-12s %-10s%n", "BookID", "Route", "Seat", "Date", "Price");
        printDivider();
        for (Booking b : bookings) {
            System.out.printf("  %-8s %-7s %-5d %-12s Rs.%.2f%n",
                    b.getBookingId(), b.getRouteId(), b.getSeatNumber(),
                    b.getTravelDate(), b.getTicketPrice());
        }

        String bookingId = prompt("Enter Booking ID to cancel (or 0 to go back)");
        if (bookingId.equals("0")) return;

        if (!confirm("Are you sure you want to cancel booking " + bookingId + "?")) {
            printInfo("Cancellation aborted.");
            pause();
            return;
        }

        if (bookingService.cancelBooking(bookingId, currentUser.getUserId())) {
            printSuccess("Booking " + bookingId + " has been cancelled.");
        } else {
            printError("Unable to cancel booking. Check the booking ID.");
        }
        pause();
    }

    // ===================== PROFILE =====================
    private void myProfile() {
        while (true) {
            printHeader("MY PROFILE");
            System.out.println("  Username : " + currentUser.getUsername());
            System.out.println("  Name     : " + currentUser.getName());
            System.out.println("  Email    : " + currentUser.getEmail());
            System.out.println("  Phone    : " + currentUser.getPhone());
            System.out.println("  Bookings : " + currentUser.getBookingIds().size());
            printDivider();
            printMenuItem(1, "Update Name");
            printMenuItem(2, "Update Email");
            printMenuItem(3, "Update Phone");
            printMenuItem(4, "Change Password");
            printMenuItem(0, "Back");
            printDivider();

            switch (prompt("Select option")) {
                case "1" -> {
                    String name = prompt("New Name");
                    userService.updateProfile(currentUser.getUserId(), name, null, null, null);
                    currentUser.setName(name);
                    printSuccess("Name updated.");
                }
                case "2" -> {
                    String email = prompt("New Email");
                    userService.updateProfile(currentUser.getUserId(), null, email, null, null);
                    currentUser.setEmail(email);
                    printSuccess("Email updated.");
                }
                case "3" -> {
                    String phone = prompt("New Phone");
                    userService.updateProfile(currentUser.getUserId(), null, null, phone, null);
                    currentUser.setPhone(phone);
                    printSuccess("Phone updated.");
                }
                case "4" -> {
                    String oldPw = promptPassword("Current Password");
                    if (!oldPw.equals(currentUser.getPassword())) {
                        printError("Incorrect current password.");
                    } else {
                        String newPw = promptPassword("New Password");
                        String confirm = promptPassword("Confirm New Password");
                        if (!newPw.equals(confirm)) {
                            printError("Passwords do not match.");
                        } else {
                            userService.updateProfile(currentUser.getUserId(), null, null, null, newPw);
                            currentUser.setPassword(newPw);
                            printSuccess("Password changed successfully.");
                        }
                    }
                }
                case "0" -> { return; }
                default -> printError("Invalid option.");
            }
            pause();
        }
    }
}
