package com.ticketsystem.ui;

import com.ticketsystem.db.DatabaseManager;
import com.ticketsystem.model.*;
import com.ticketsystem.service.*;

import java.util.*;

import static com.ticketsystem.util.ConsoleUtils.*;

public class UserMenu {
    private final BusService busService;
    private final FoodService foodService;
    private final BookingService bookingService;
    private final UserService userService;
    private final PaymentService paymentService;
    private User currentUser;
    private final DatabaseManager db;

    public UserMenu(DatabaseManager db, User user) {
        this.db = db;
        this.busService = new BusService(db);
        this.foodService = new FoodService(db);
        this.bookingService = new BookingService(db);
        this.userService = new UserService(db);
        this.paymentService = new PaymentService(db);
        this.currentUser = user;
    }

    public void show() {
        while (true) {
            printHeader("USER DASHBOARD");
            System.out.println(GREEN + "  Logged in as: " + currentUser.getName() + RESET);
            printDivider();
            printMenuItem(1, "Search & Book Bus Tickets");
            printMenuItem(2, "My Bookings");
            printMenuItem(3, "Order Food at Bus Stop");
            printMenuItem(4, "Browse Food Vendors at Stops");
            printMenuItem(5, "Cancel a Booking");
            printMenuItem(6, "My Profile");
            printMenuItem(0, "Logout");
            printDivider();
            switch (prompt("Select option")) {
                case "1" -> searchAndBook();
                case "2" -> myBookings();
                case "3" -> orderFoodMenu();
                case "4" -> browseFoodVendors();
                case "5" -> cancelBooking();
                case "6" -> myProfile();
                case "0" -> { printInfo("Logging out..."); return; }
                default  -> printError("Invalid option.");
            }
        }
    }

    // ===================== SEARCH & BOOK =====================
    private void searchAndBook() {
        printHeader("SEARCH BUS TICKETS");
        String source = prompt("From (City)");
        String dest   = prompt("To   (City)");
        String date   = prompt("Travel Date (DD-MM-YYYY)");

        List<Route> routes = busService.searchRoutes(source, dest);
        if (routes.isEmpty()) {
            printError("No routes found for " + source + " -> " + dest + ".");
            pause();
            return;
        }

        printSection("AVAILABLE ROUTES");
        System.out.printf("  %-6s %-14s %-14s %-7s %-7s %-10s %-5s %-14s%n",
                "ID", "Source", "Dest", "Dep", "Arr", "Price", "Seats", "Bus Type");
        printDivider();
        for (Route r : routes) {
            Bus bus = busService.getBusById(r.getBusId());
            String busType = bus != null ? bus.getType() : "?";
            int avail = bus != null ? bus.getAvailableSeats() : 0;
            String availColor = avail > 5 ? GREEN : avail > 0 ? YELLOW : RED;
            System.out.printf("  %-6s %-14s %-14s %-7s %-7s Rs.%-7.0f %s%-5d%s %-14s%n",
                    r.getRouteId(), r.getSource(), r.getDestination(),
                    r.getDepartureTime(), r.getArrivalTime(), r.getBasePrice(),
                    availColor, avail, RESET, busType);
        }
        printDivider();

        String routeId = prompt("Enter Route ID (or 0 to cancel)");
        if (routeId.equals("0")) return;

        Route selected = routes.stream().filter(r -> r.getRouteId().equals(routeId)).findFirst().orElse(null);
        if (selected == null) { printError("Invalid Route ID."); pause(); return; }

        Bus bus = busService.getBusById(selected.getBusId());
        if (bus == null || !"ACTIVE".equals(bus.getStatus())) {
            printError("Bus is not available.");
            pause();
            return;
        }
        if (bus.getAvailableSeats() <= 0) {
            printError("No seats available on this bus.");
            pause();
            return;
        }

        showSeatMap(bus, routeId, date);
        int seat = promptInt("Choose Seat Number (1-" + bus.getTotalSeats() + ")");
        if (seat < 1 || seat > bus.getTotalSeats()) { printError("Invalid seat number."); pause(); return; }

        // Booking summary
        System.out.println(BOLD + "\n  ===== BOOKING SUMMARY =====" + RESET);
        printDivider();
        System.out.println("  Route    : " + selected.getSource() + " -> " + selected.getDestination());
        System.out.println("  Date     : " + date);
        System.out.println("  Bus      : " + bus.getBusName() + " (" + bus.getType() + ")");
        System.out.println("  Seat     : " + seat);
        System.out.printf("  Price    : Rs.%.2f%n", selected.getBasePrice());
        printDivider();

        if (!confirm("Confirm booking?")) { printInfo("Booking cancelled."); pause(); return; }

        Booking booking = bookingService.bookTicket(
                currentUser.getUserId(), routeId, bus.getBusId(), seat, date, selected.getBasePrice());
        if (booking == null) {
            printError("Booking failed. Seat " + seat + " may already be taken.");
            pause();
            return;
        }

        printSuccess("Booking initiated! Booking ID: " + booking.getBookingId());
        printInfo("Proceeding to payment...");

        if (processPayment(booking)) {
            printSuccess("Payment successful! Booking confirmed.");
            printTicket(booking, selected, bus);

            if (!selected.getStopIds().isEmpty() && confirm("\nPre-order food at a bus stop?")) {
                orderFoodForBooking(booking, selected);
            }
        } else {
            printError("Payment failed. Booking cancelled.");
            // Cancel the pending booking
            bookingService.cancelBooking(booking.getBookingId(), currentUser.getUserId(), false);
        }
        pause();
    }

    private void showSeatMap(Bus bus, String routeId, String date) {
        int[] booked = bookingService.getBookedSeats(routeId, date);
        Set<Integer> bookedSet = new HashSet<>();
        for (int s : booked) bookedSet.add(s);

        printSection("SEAT MAP  [ " + GREEN + "O" + RESET + "=Available  " + RED + "X" + RESET + "=Booked ]");
        int total = bus.getTotalSeats();
        for (int i = 1; i <= total; i++) {
            String cell = String.format("%s%3s%s", bookedSet.contains(i) ? RED : GREEN,
                    (bookedSet.contains(i) ? "X" : "O") + i, RESET);
            System.out.print(cell);
            if (i % 4 == 0) System.out.println();
        }
        if (total % 4 != 0) System.out.println();
    }

    private boolean processPayment(Booking booking) {
        printHeader("PAYMENT OPTIONS");
        printMenuItem(1, "QR Code Payment");
        printMenuItem(2, "Credit Card");
        printMenuItem(3, "Debit Card");
        printMenuItem(0, "Cancel Payment");
        printDivider();

        String choice = prompt("Select payment method");
        switch (choice) {
            case "1" -> {
                return processQRPayment(booking);
            }
            case "2" -> {
                return processCardPayment(booking, "CREDIT_CARD");
            }
            case "3" -> {
                return processCardPayment(booking, "DEBIT_CARD");
            }
            case "0" -> {
                return false;
            }
            default -> {
                printError("Invalid option.");
                return false;
            }
        }
    }

    private boolean processQRPayment(Booking booking) {
        printHeader("QR CODE PAYMENT");
        Payment payment = paymentService.initiatePayment(booking.getBookingId(), "QR", booking.getTicketPrice());

        System.out.println(YELLOW + "Scan the QR code below with your payment app:" + RESET);
        System.out.println();
        System.out.println(paymentService.generateQRCode(payment.getPaymentId(), payment.getAmount()));
        System.out.println();
        printInfo("Payment ID: " + payment.getPaymentId());
        System.out.printf("Amount: Rs.%.2f%n", payment.getAmount());

        if (confirm("Have you completed the payment?")) {
            String transactionId = paymentService.generateTransactionId();
            return paymentService.completeQRPayment(payment.getPaymentId(), transactionId);
        }
        return false;
    }

    private boolean processCardPayment(Booking booking, String cardType) {
        printHeader(cardType.replace("_", " ") + " PAYMENT");
        Payment payment = paymentService.initiatePayment(booking.getBookingId(), cardType, booking.getTicketPrice());

        String cardNumber = prompt("Enter " + cardType.toLowerCase().replace("_", " ") + " number (16 digits)");
        if (cardNumber.length() != 16 || !cardNumber.matches("\\d+")) {
            printError("Invalid card number.");
            return false;
        }

        String expiry = prompt("Expiry date (MM/YY)");
        if (!expiry.matches("\\d{2}/\\d{2}")) {
            printError("Invalid expiry format. Use MM/YY");
            return false;
        }

        String cvv = prompt("CVV (3 digits)");
        if (cvv.length() != 3 || !cvv.matches("\\d+")) {
            printError("Invalid CVV.");
            return false;
        }

        String cardHolderName = prompt("Card holder name");

        printSection("PAYMENT SUMMARY");
        System.out.println("Card Type: " + cardType.replace("_", " "));
        System.out.println("Card Number: ****-****-****-" + cardNumber.substring(12));
        System.out.println("Card Holder: " + cardHolderName);
        System.out.printf("Amount: Rs.%.2f%n", payment.getAmount());

        if (!confirm("Confirm payment?")) {
            return false;
        }

        // Simulate payment processing
        printInfo("Processing payment...");
        try {
            Thread.sleep(2000); // Simulate processing time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        String transactionId = paymentService.generateTransactionId();
        return paymentService.completePayment(payment.getPaymentId(), transactionId, cardNumber, cardHolderName);
    }

    private void printTicket(Booking b, Route r, Bus bus) {
        String ticket =
            "\n  ========= BUS TICKET =========\n" +
            "  Booking ID  : " + b.getBookingId() + "\n" +
            "  Passenger   : " + currentUser.getName() + "\n" +
            "  Route       : " + r.getSource() + "  -->  " + r.getDestination() + "\n" +
            "  Travel Date : " + b.getTravelDate() + "\n" +
            "  Bus         : " + bus.getBusName() + " (" + bus.getType() + ")\n" +
            "  Bus No.     : " + bus.getBusNumber() + "\n" +
            "  Departure   : " + r.getDepartureTime() + "\n" +
            "  Arrival     : " + r.getArrivalTime() + "\n" +
            "  Seat No.    : " + b.getSeatNumber() + "\n" +
            String.format("  Amount Paid : Rs.%.2f%n", b.getTicketPrice()) +
            "  Status      : " + b.getStatus() + "\n" +
            "  Booked On   : " + b.getBookingTime() + "\n" +
            "  ==============================";
        printReceipt(ticket);
    }

    // ===================== MY BOOKINGS =====================
    private void myBookings() {
        printHeader("MY BOOKINGS");
        List<Booking> bookings = bookingService.getUserBookings(currentUser.getUserId());
        if (bookings.isEmpty()) { printWarning("You have no bookings yet."); pause(); return; }

        System.out.printf("  %-8s %-7s %4s %-12s %9s %9s %-10s%n",
                "BookID", "Route", "Seat", "Date", "Ticket", "Food", "Status");
        printDivider();
        for (Booking b : bookings) {
            String statusColor = b.getStatus().equals("CONFIRMED") ? GREEN : RED;
            System.out.printf("  %-8s %-7s %4d %-12s Rs.%-6.0f Rs.%-6.0f %s%-10s%s%n",
                    b.getBookingId(), b.getRouteId(), b.getSeatNumber(), b.getTravelDate(),
                    b.getTicketPrice(), b.getTotalFoodCost(), statusColor, b.getStatus(), RESET);
        }

        String id = prompt("\nEnter Booking ID for full details (or Enter to go back)");
        if (!id.isEmpty()) {
            Booking b = bookings.stream().filter(x -> x.getBookingId().equals(id)).findFirst().orElse(null);
            if (b != null) printBookingDetail(b);
            else printError("Booking not found.");
        }
        pause();
    }

    private void printBookingDetail(Booking b) {
        Route r = busService.getRouteById(b.getRouteId());
        Bus bus = busService.getBusById(b.getBusId());
        printDivider();
        System.out.println(BOLD + "  BOOKING DETAILS" + RESET);
        System.out.println("  Booking ID   : " + b.getBookingId());
        if (r != null)   System.out.println("  Route        : " + r.getSource() + " -> " + r.getDestination());
        if (bus != null) System.out.println("  Bus          : " + bus.getBusName() + " (" + bus.getType() + ")");
        System.out.println("  Seat         : " + b.getSeatNumber());
        System.out.println("  Travel Date  : " + b.getTravelDate());
        System.out.println("  Booked On    : " + b.getBookingTime());
        System.out.printf("  Ticket Price : Rs.%.2f%n", b.getTicketPrice());
        System.out.printf("  Food Cost    : Rs.%.2f%n", b.getTotalFoodCost());
        System.out.printf("  Grand Total  : Rs.%.2f%n", b.getGrandTotal());
        System.out.println("  Status       : " + (b.getStatus().equals("CONFIRMED") ?
                GREEN + b.getStatus() + RESET : RED + b.getStatus() + RESET));

        // Payment details
        List<Payment> payments = paymentService.getPaymentsByBookingId(b.getBookingId());
        if (!payments.isEmpty()) {
            System.out.println(YELLOW + "\n  Payment Details:" + RESET);
            for (Payment p : payments) {
                System.out.println("  Method: " + p.getPaymentMethod());
                if (p.getCardNumber() != null) {
                    System.out.println("  Card: " + p.getMaskedCardNumber());
                }
                System.out.println("  Transaction: " + p.getTransactionId());
                System.out.println("  Paid On: " + p.getPaymentTime());
                System.out.println("  Status: " + (p.getStatus().equals("COMPLETED") ?
                        GREEN + p.getStatus() + RESET : RED + p.getStatus() + RESET));
            }
        }

        if (!b.getFoodOrders().isEmpty()) {
            System.out.println(YELLOW + "\n  Food Orders:" + RESET);
            for (FoodOrder fo : b.getFoodOrders()) {
                FoodVendor v = foodService.getVendorById(fo.getVendorId());
                System.out.println("  Vendor: " + (v != null ? v.getVendorName() : fo.getVendorId()) +
                        " | Order: " + fo.getOrderId());
                for (FoodOrder.OrderItem oi : fo.getItems()) System.out.println(oi);
                System.out.printf("  Subtotal: Rs.%.2f%n", fo.getTotalCost());
            }
        }
    }

    // ===================== ORDER FOOD =====================
    private void orderFoodMenu() {
        printHeader("ORDER FOOD AT BUS STOP");
        List<Booking> active = bookingService.getUserBookings(currentUser.getUserId()).stream()
                .filter(b -> b.getStatus().equals("CONFIRMED")).toList();

        if (active.isEmpty()) { printWarning("No active confirmed bookings found."); pause(); return; }

        System.out.println(BOLD + "  Your Active Bookings:" + RESET);
        printDivider();
        for (Booking b : active) {
            Route r = busService.getRouteById(b.getRouteId());
            String label = r != null ? r.getSource() + " -> " + r.getDestination() : b.getRouteId();
            System.out.printf("  [%s] %-30s Seat %2d | %s%n",
                    b.getBookingId(), label, b.getSeatNumber(), b.getTravelDate());
        }
        printDivider();

        String bookingId = prompt("Enter Booking ID (or 0 to go back)");
        if (bookingId.equals("0")) return;

        Booking booking = active.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst().orElse(null);
        if (booking == null) { printError("Booking not found."); pause(); return; }

        Route route = busService.getRouteById(booking.getRouteId());
        if (route == null || route.getStopIds().isEmpty()) {
            printError("No stops available on this route.");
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
                List<FoodVendor> vendors = foodService.getVendorsByStop(stopId);
                long openCount = vendors.stream().filter(FoodVendor::isOpen).count();
                System.out.printf("  [%s] %-30s %-14s Arr: %-7s Vendors: %d (Open: %d)%n",
                        stop.getStopId(), stop.getStopName(), stop.getCity(),
                        stop.getArrivalTime(), vendors.size(), openCount);
            }
        }

        String stopId = prompt("Select Stop ID (or 0 to cancel)");
        if (stopId.equals("0")) return;

        Stop stop = stops.stream().filter(s -> s.getStopId().equals(stopId)).findFirst().orElse(null);
        if (stop == null) { printError("Invalid Stop ID."); return; }

        List<FoodVendor> vendors = foodService.getVendorsByStop(stopId).stream()
                .filter(FoodVendor::isOpen).toList();
        if (vendors.isEmpty()) { printWarning("No open vendors at this stop."); return; }

        printSection("VENDORS AT " + stop.getStopName().toUpperCase());
        for (FoodVendor v : vendors) {
            System.out.printf("  [%s] %-26s | %s%n", v.getVendorId(), v.getVendorName(), v.getCuisineType());
        }

        String vendorId = prompt("Select Vendor ID (or 0 to cancel)");
        if (vendorId.equals("0")) return;

        FoodVendor vendor = vendors.stream().filter(v -> v.getVendorId().equals(vendorId)).findFirst().orElse(null);
        if (vendor == null) { printError("Invalid Vendor ID."); return; }

        List<FoodItem> availItems = vendor.getMenu().stream().filter(FoodItem::isAvailable).toList();
        if (availItems.isEmpty()) { printWarning("No items currently available."); return; }

        printSection("MENU: " + vendor.getVendorName());
        System.out.printf("  %-8s %-26s %-12s %-10s%n", "ID", "Item", "Category", "Price");
        printDivider();
        for (FoodItem item : availItems) {
            System.out.printf("  %-8s %-26s %-12s Rs.%.2f%n",
                    item.getItemId(), item.getItemName(), item.getCategory(), item.getPrice());
        }

        List<FoodOrder.OrderItem> cart = new ArrayList<>();

        while (true) {
            String itemId = prompt("\nItem ID to add (or 'done' / '0' to cancel)");
            if (itemId.equals("0")) return;
            if (itemId.equalsIgnoreCase("done")) break;

            FoodItem item = availItems.stream().filter(i -> i.getItemId().equals(itemId)).findFirst().orElse(null);
            if (item == null) { printError("Item not found."); continue; }

            int qty = promptInt("Quantity");
            if (qty <= 0) { printError("Invalid quantity."); continue; }

            cart.add(new FoodOrder.OrderItem(item.getItemId(), item.getItemName(), qty, item.getPrice()));
            printSuccess(String.format("Added: %s x%d = Rs.%.2f", item.getItemName(), qty, qty * item.getPrice()));
        }

        if (cart.isEmpty()) { printWarning("No items selected."); return; }

        printSection("ORDER SUMMARY");
        double total = 0;
        for (FoodOrder.OrderItem oi : cart) { System.out.println(oi); total += oi.getSubtotal(); }
        System.out.printf("  Total: Rs.%.2f%n", total);

        if (!confirm("Confirm food order?")) { printInfo("Order cancelled."); return; }

        FoodOrder order = bookingService.orderFood(booking.getBookingId(), vendorId, stopId, cart);
        if (order != null) {
            printSuccess("Food order placed! Order ID: " + order.getOrderId());
            printInfo("Your food will be ready at " + stop.getStopName() + ", " + stop.getCity());
        } else {
            printError("Failed to place order.");
        }
    }

    // ===================== BROWSE VENDORS =====================
    private void browseFoodVendors() {
        printHeader("FOOD VENDORS AT BUS STOPS");
        List<Stop> stops = busService.getAllStops();
        boolean anyVendor = false;
        for (Stop stop : stops) {
            List<FoodVendor> vendors = foodService.getVendorsByStop(stop.getStopId());
            if (vendors.isEmpty()) continue;
            anyVendor = true;
            System.out.println(YELLOW + BOLD + "\n  " + stop.getStopName() + ", " + stop.getCity() +
                    "  (Est. Arrival: " + stop.getArrivalTime() + ")" + RESET);
            for (FoodVendor v : vendors) {
                String statusLabel = v.isOpen() ? GREEN + "OPEN" + RESET : RED + "CLOSED" + RESET;
                System.out.printf("    [%s] %-26s | %-20s | %s%n",
                        v.getVendorId(), v.getVendorName(), v.getCuisineType(), statusLabel);
                for (FoodItem item : v.getMenu()) {
                    if (item.isAvailable()) {
                        System.out.printf("       %-26s %-12s Rs.%.2f%n",
                                item.getItemName(), item.getCategory(), item.getPrice());
                    }
                }
            }
        }
        if (!anyVendor) printWarning("No food vendors registered yet.");
        pause();
    }

    // ===================== CANCEL BOOKING =====================
    private void cancelBooking() {
        printHeader("CANCEL BOOKING");
        List<Booking> active = bookingService.getUserBookings(currentUser.getUserId()).stream()
                .filter(b -> b.getStatus().equals("CONFIRMED")).toList();

        if (active.isEmpty()) { printWarning("No active bookings to cancel."); pause(); return; }

        System.out.printf("  %-8s %-7s %4s %-12s %-10s%n", "BookID", "Route", "Seat", "Date", "Price");
        printDivider();
        for (Booking b : active) {
            System.out.printf("  %-8s %-7s %4d %-12s Rs.%.2f%n",
                    b.getBookingId(), b.getRouteId(), b.getSeatNumber(),
                    b.getTravelDate(), b.getTicketPrice());
        }

        String bookingId = prompt("Booking ID to cancel (or 0 to go back)");
        if (bookingId.equals("0")) return;

        if (!confirm("Cancel booking " + bookingId + "? (Seat will be released)")) {
            printInfo("Cancellation aborted.");
            pause();
            return;
        }

        if (bookingService.cancelBooking(bookingId, currentUser.getUserId(), false))
            printSuccess("Booking " + bookingId + " has been cancelled.");
        else
            printError("Cancellation failed. Check Booking ID.");
        pause();
    }

    // ===================== PROFILE =====================
    private void myProfile() {
        while (true) {
            printHeader("MY PROFILE");
            System.out.println("  User ID  : " + currentUser.getUserId());
            System.out.println("  Username : " + currentUser.getUsername());
            System.out.println("  Name     : " + currentUser.getName());
            System.out.println("  Email    : " + currentUser.getEmail());
            System.out.println("  Phone    : " + currentUser.getPhone());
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
                    if (!name.isEmpty()) { userService.updateProfile(currentUser.getUserId(), name, null, null, null); currentUser.setName(name); printSuccess("Name updated."); }
                }
                case "2" -> {
                    String email = prompt("New Email");
                    if (!email.isEmpty()) { userService.updateProfile(currentUser.getUserId(), null, email, null, null); currentUser.setEmail(email); printSuccess("Email updated."); }
                }
                case "3" -> {
                    String phone = prompt("New Phone");
                    if (!phone.isEmpty()) { userService.updateProfile(currentUser.getUserId(), null, null, phone, null); currentUser.setPhone(phone); printSuccess("Phone updated."); }
                }
                case "4" -> {
                    String oldPw = promptPassword("Current Password");
                    if (!oldPw.equals(currentUser.getPassword())) { printError("Incorrect current password."); }
                    else {
                        String newPw  = promptPassword("New Password");
                        String confirm = promptPassword("Confirm New Password");
                        if (!newPw.equals(confirm)) { printError("Passwords do not match."); }
                        else {
                            userService.updateProfile(currentUser.getUserId(), null, null, null, newPw);
                            currentUser.setPassword(newPw);
                            printSuccess("Password changed.");
                        }
                    }
                }
                case "0" -> { return; }
                default  -> printError("Invalid option.");
            }
            pause();
        }
    }
}
