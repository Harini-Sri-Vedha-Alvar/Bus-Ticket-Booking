package com.ticketsystem.ui;

import com.ticketsystem.data.DataStore;
import com.ticketsystem.model.*;
import com.ticketsystem.service.*;
import com.ticketsystem.util.ConsoleUtils;

import java.util.Collection;
import java.util.List;

import static com.ticketsystem.util.ConsoleUtils.*;

public class AdminMenu {
    private final BusService busService;
    private final FoodService foodService;
    private final BookingService bookingService;
    private final UserService userService;
    private final User admin;

    public AdminMenu(DataStore dataStore, User admin) {
        this.busService = new BusService(dataStore);
        this.foodService = new FoodService(dataStore);
        this.bookingService = new BookingService(dataStore);
        this.userService = new UserService(dataStore);
        this.admin = admin;
    }

    public void show() {
        while (true) {
            printHeader("ADMIN DASHBOARD");
            System.out.println(GREEN + "  Welcome, " + admin.getName() + RESET);
            printDivider();
            printMenuItem(1, "Manage Buses");
            printMenuItem(2, "Manage Routes");
            printMenuItem(3, "Manage Stops");
            printMenuItem(4, "Manage Food Vendors & Menu");
            printMenuItem(5, "View All Bookings");
            printMenuItem(6, "View All Users");
            printMenuItem(7, "Revenue Report");
            printMenuItem(0, "Logout");
            printDivider();

            String choice = prompt("Select option");
            switch (choice) {
                case "1" -> manageBuses();
                case "2" -> manageRoutes();
                case "3" -> manageStops();
                case "4" -> manageVendors();
                case "5" -> viewAllBookings();
                case "6" -> viewAllUsers();
                case "7" -> revenueReport();
                case "0" -> { printInfo("Logging out..."); return; }
                default -> printError("Invalid option.");
            }
        }
    }

    // ===================== BUS MANAGEMENT =====================
    private void manageBuses() {
        while (true) {
            printHeader("BUS MANAGEMENT");
            printMenuItem(1, "View All Buses");
            printMenuItem(2, "Add New Bus");
            printMenuItem(3, "Update Bus");
            printMenuItem(4, "Toggle Bus Status (Active/Inactive)");
            printMenuItem(5, "Remove Bus");
            printMenuItem(0, "Back");
            printDivider();

            switch (prompt("Select option")) {
                case "1" -> listBuses();
                case "2" -> addBus();
                case "3" -> updateBus();
                case "4" -> toggleBusStatus();
                case "5" -> removeBus();
                case "0" -> { return; }
                default -> printError("Invalid option.");
            }
        }
    }

    private void listBuses() {
        printSection("ALL BUSES");
        Collection<Bus> buses = busService.getAllBuses();
        if (buses.isEmpty()) { printWarning("No buses found."); pause(); return; }
        System.out.printf("  %-6s %-15s %-25s %-12s %-8s %-8s %-8s%n",
                "ID", "Bus No.", "Name", "Type", "Total", "Avail", "Status");
        printDivider();
        for (Bus b : buses) {
            System.out.printf("  %-6s %-15s %-25s %-12s %-8d %-8d %-8s%n",
                    b.getBusId(), b.getBusNumber(), b.getBusName(), b.getType(),
                    b.getTotalSeats(), b.getAvailableSeats(), b.getStatus());
        }
        pause();
    }

    private void addBus() {
        printSection("ADD NEW BUS");
        String busNo = prompt("Bus Number");
        String busName = prompt("Bus Name");
        System.out.println("  Types: AC / NON-AC / SLEEPER / SEMI-SLEEPER");
        String type = prompt("Bus Type");
        int seats = promptInt("Total Seats");
        Bus bus = busService.addBus(busNo, busName, type.toUpperCase(), seats);
        printSuccess("Bus added: " + bus.getBusId() + " - " + bus.getBusName());
        pause();
    }

    private void updateBus() {
        printSection("UPDATE BUS");
        listBuses();
        String busId = prompt("Enter Bus ID to update");
        Bus bus = busService.getBusById(busId);
        if (bus == null) { printError("Bus not found."); pause(); return; }
        System.out.println(BLUE + "Current: " + bus + RESET);
        System.out.println("(Press Enter to keep current value)");
        String busNo = prompt("New Bus Number [" + bus.getBusNumber() + "]");
        String busName = prompt("New Bus Name [" + bus.getBusName() + "]");
        String type = prompt("New Type [" + bus.getType() + "]");
        String seatsStr = prompt("New Total Seats [" + bus.getTotalSeats() + "]");
        int seats = seatsStr.isEmpty() ? 0 : Integer.parseInt(seatsStr);
        busService.updateBus(busId, busNo, busName, type.isEmpty() ? null : type.toUpperCase(), seats);
        printSuccess("Bus updated successfully.");
        pause();
    }

    private void toggleBusStatus() {
        listBuses();
        String busId = prompt("Enter Bus ID");
        if (busService.toggleBusStatus(busId)) printSuccess("Bus status toggled.");
        else printError("Bus not found.");
        pause();
    }

    private void removeBus() {
        listBuses();
        String busId = prompt("Enter Bus ID to remove");
        if (confirm("Are you sure you want to remove bus " + busId + "?")) {
            if (busService.removeBus(busId)) printSuccess("Bus removed.");
            else printError("Bus not found.");
        }
        pause();
    }

    // ===================== ROUTE MANAGEMENT =====================
    private void manageRoutes() {
        while (true) {
            printHeader("ROUTE MANAGEMENT");
            printMenuItem(1, "View All Routes");
            printMenuItem(2, "Add New Route");
            printMenuItem(3, "Update Route");
            printMenuItem(4, "Add Stop to Route");
            printMenuItem(5, "Remove Route");
            printMenuItem(0, "Back");
            printDivider();

            switch (prompt("Select option")) {
                case "1" -> listRoutes();
                case "2" -> addRoute();
                case "3" -> updateRoute();
                case "4" -> addStopToRoute();
                case "5" -> removeRoute();
                case "0" -> { return; }
                default -> printError("Invalid option.");
            }
        }
    }

    private void listRoutes() {
        printSection("ALL ROUTES");
        Collection<Route> routes = busService.getAllRoutes();
        if (routes.isEmpty()) { printWarning("No routes found."); pause(); return; }
        System.out.printf("  %-6s %-15s %-15s %-6s %-7s %-7s %-8s %-6s%n",
                "ID", "Source", "Dest", "BusID", "Dep", "Arr", "Price", "Stops");
        printDivider();
        for (Route r : routes) {
            System.out.printf("  %-6s %-15s %-15s %-6s %-7s %-7s Rs.%-5.0f %-6d%n",
                    r.getRouteId(), r.getSource(), r.getDestination(), r.getBusId(),
                    r.getDepartureTime(), r.getArrivalTime(), r.getBasePrice(), r.getStopIds().size());
        }
        pause();
    }

    private void addRoute() {
        printSection("ADD NEW ROUTE");
        listBuses();
        String busId = prompt("Bus ID");
        if (busService.getBusById(busId) == null) { printError("Bus not found."); pause(); return; }
        String source = prompt("Source City");
        String dest = prompt("Destination City");
        String dep = prompt("Departure Time (e.g., 07:00)");
        String arr = prompt("Arrival Time (e.g., 12:00)");
        double price = promptDouble("Base Price (Rs.)");
        Route route = busService.addRoute(source, dest, busId, dep, arr, price);
        printSuccess("Route added: " + route.getRouteId());
        pause();
    }

    private void updateRoute() {
        listRoutes();
        String routeId = prompt("Enter Route ID to update");
        Route route = busService.getRouteById(routeId);
        if (route == null) { printError("Route not found."); pause(); return; }
        System.out.println(BLUE + "Current: " + route + RESET);
        System.out.println("(Press Enter to keep current value)");
        String source = prompt("Source [" + route.getSource() + "]");
        String dest = prompt("Destination [" + route.getDestination() + "]");
        String busId = prompt("Bus ID [" + route.getBusId() + "]");
        String dep = prompt("Departure [" + route.getDepartureTime() + "]");
        String arr = prompt("Arrival [" + route.getArrivalTime() + "]");
        String priceStr = prompt("Price [" + route.getBasePrice() + "]");
        double price = priceStr.isEmpty() ? 0 : Double.parseDouble(priceStr);
        busService.updateRoute(routeId, source, dest, busId, dep, arr, price);
        printSuccess("Route updated.");
        pause();
    }

    private void addStopToRoute() {
        listRoutes();
        String routeId = prompt("Enter Route ID");
        listStops();
        String stopId = prompt("Enter Stop ID to add");
        if (busService.addStopToRoute(routeId, stopId)) printSuccess("Stop added to route.");
        else printError("Route not found.");
        pause();
    }

    private void removeRoute() {
        listRoutes();
        String routeId = prompt("Enter Route ID to remove");
        if (confirm("Remove route " + routeId + "?")) {
            if (busService.removeRoute(routeId)) printSuccess("Route removed.");
            else printError("Route not found.");
        }
        pause();
    }

    // ===================== STOP MANAGEMENT =====================
    private void manageStops() {
        while (true) {
            printHeader("STOP MANAGEMENT");
            printMenuItem(1, "View All Stops");
            printMenuItem(2, "Add New Stop");
            printMenuItem(3, "Update Stop");
            printMenuItem(0, "Back");
            printDivider();

            switch (prompt("Select option")) {
                case "1" -> listStops();
                case "2" -> addStop();
                case "3" -> updateStop();
                case "0" -> { return; }
                default -> printError("Invalid option.");
            }
        }
    }

    private void listStops() {
        printSection("ALL STOPS");
        Collection<Stop> stops = busService.getAllStops();
        if (stops.isEmpty()) { printWarning("No stops found."); pause(); return; }
        System.out.printf("  %-6s %-30s %-15s %-8s %-8s%n",
                "ID", "Name", "City", "Arrival", "Vendors");
        printDivider();
        for (Stop s : stops) {
            System.out.printf("  %-6s %-30s %-15s %-8s %-8d%n",
                    s.getStopId(), s.getStopName(), s.getCity(),
                    s.getArrivalTime(), s.getVendorIds().size());
        }
        pause();
    }

    private void addStop() {
        printSection("ADD NEW STOP");
        String name = prompt("Stop Name");
        String city = prompt("City");
        String arrival = prompt("Scheduled Arrival Time (e.g., 09:30)");
        Stop stop = busService.addStop(name, city, arrival);
        printSuccess("Stop added: " + stop.getStopId() + " - " + stop.getStopName());
        pause();
    }

    private void updateStop() {
        listStops();
        String stopId = prompt("Enter Stop ID to update");
        Stop stop = busService.getStopById(stopId);
        if (stop == null) { printError("Stop not found."); pause(); return; }
        String name = prompt("New Name [" + stop.getStopName() + "]");
        String city = prompt("New City [" + stop.getCity() + "]");
        String arrival = prompt("New Arrival [" + stop.getArrivalTime() + "]");
        busService.updateStop(stopId, name, city, arrival);
        printSuccess("Stop updated.");
        pause();
    }

    // ===================== VENDOR MANAGEMENT =====================
    private void manageVendors() {
        while (true) {
            printHeader("FOOD VENDOR MANAGEMENT");
            printMenuItem(1, "View All Vendors");
            printMenuItem(2, "Add New Vendor");
            printMenuItem(3, "Update Vendor");
            printMenuItem(4, "Toggle Vendor Open/Closed");
            printMenuItem(5, "Manage Menu Items");
            printMenuItem(0, "Back");
            printDivider();

            switch (prompt("Select option")) {
                case "1" -> listVendors();
                case "2" -> addVendor();
                case "3" -> updateVendor();
                case "4" -> toggleVendorStatus();
                case "5" -> manageMenu();
                case "0" -> { return; }
                default -> printError("Invalid option.");
            }
        }
    }

    private void listVendors() {
        printSection("ALL FOOD VENDORS");
        Collection<FoodVendor> vendors = foodService.getAllVendors();
        if (vendors.isEmpty()) { printWarning("No vendors found."); pause(); return; }
        System.out.printf("  %-6s %-25s %-6s %-20s %-6s %-6s%n",
                "ID", "Name", "Stop", "Cuisine", "Items", "Open");
        printDivider();
        for (FoodVendor v : vendors) {
            System.out.printf("  %-6s %-25s %-6s %-20s %-6d %-6s%n",
                    v.getVendorId(), v.getVendorName(), v.getStopId(),
                    v.getCuisineType(), v.getMenu().size(), v.isOpen() ? "Yes" : "No");
        }
        pause();
    }

    private void addVendor() {
        printSection("ADD NEW VENDOR");
        listStops();
        String stopId = prompt("Stop ID for this vendor");
        if (busService.getStopById(stopId) == null) { printError("Stop not found."); pause(); return; }
        String name = prompt("Vendor Name");
        String cuisine = prompt("Cuisine Type");
        FoodVendor vendor = foodService.addVendor(name, stopId, cuisine);
        if (vendor != null) printSuccess("Vendor added: " + vendor.getVendorId());
        else printError("Failed to add vendor.");
        pause();
    }

    private void updateVendor() {
        listVendors();
        String vendorId = prompt("Enter Vendor ID to update");
        FoodVendor vendor = foodService.getVendorById(vendorId);
        if (vendor == null) { printError("Vendor not found."); pause(); return; }
        String name = prompt("New Name [" + vendor.getVendorName() + "]");
        String cuisine = prompt("New Cuisine [" + vendor.getCuisineType() + "]");
        foodService.updateVendor(vendorId, name, cuisine);
        printSuccess("Vendor updated.");
        pause();
    }

    private void toggleVendorStatus() {
        listVendors();
        String vendorId = prompt("Enter Vendor ID");
        if (foodService.toggleVendorStatus(vendorId)) printSuccess("Vendor status toggled.");
        else printError("Vendor not found.");
        pause();
    }

    private void manageMenu() {
        printSection("MANAGE MENU");
        listVendors();
        String vendorId = prompt("Enter Vendor ID");
        FoodVendor vendor = foodService.getVendorById(vendorId);
        if (vendor == null) { printError("Vendor not found."); pause(); return; }

        while (true) {
            printSection("Menu: " + vendor.getVendorName());
            printMenuItem(1, "View Menu");
            printMenuItem(2, "Add Menu Item");
            printMenuItem(3, "Update Menu Item");
            printMenuItem(4, "Toggle Item Availability");
            printMenuItem(0, "Back");
            printDivider();

            switch (prompt("Select option")) {
                case "1" -> printMenu(vendor);
                case "2" -> addMenuItem(vendorId);
                case "3" -> updateMenuItem(vendorId);
                case "4" -> toggleItemAvailability(vendorId);
                case "0" -> { return; }
                default -> printError("Invalid option.");
            }
            // Refresh vendor object after changes
            vendor = foodService.getVendorById(vendorId);
        }
    }

    private void printMenu(FoodVendor vendor) {
        System.out.println(YELLOW + "\n  Menu: " + vendor.getVendorName() + " | " + vendor.getCuisineType() + RESET);
        printDivider();
        if (vendor.getMenu().isEmpty()) { printWarning("Menu is empty."); pause(); return; }
        System.out.printf("  %-6s %-25s %-12s %-10s %-12s%n", "ID", "Item", "Category", "Price", "Status");
        printDivider();
        for (FoodItem item : vendor.getMenu()) {
            System.out.printf("  %-6s %-25s %-12s Rs.%-7.2f %-12s%n",
                    item.getItemId(), item.getItemName(), item.getCategory(),
                    item.getPrice(), item.isAvailable() ? "Available" : "Unavailable");
        }
        pause();
    }

    private void addMenuItem(String vendorId) {
        printSection("ADD MENU ITEM");
        String name = prompt("Item Name");
        String desc = prompt("Description");
        System.out.println("  Categories: VEG / NON-VEG / BEVERAGE / SNACK");
        String category = prompt("Category").toUpperCase();
        double price = promptDouble("Price (Rs.)");
        FoodItem item = foodService.addMenuItem(vendorId, name, desc, price, category);
        if (item != null) printSuccess("Item added: " + item.getItemId() + " - " + item.getItemName());
        else printError("Failed to add item.");
        pause();
    }

    private void updateMenuItem(String vendorId) {
        FoodVendor vendor = foodService.getVendorById(vendorId);
        if (vendor == null || vendor.getMenu().isEmpty()) { printWarning("No items."); pause(); return; }
        printMenu(vendor);
        String itemId = prompt("Enter Item ID to update");
        FoodItem item = vendor.getMenuItemById(itemId);
        if (item == null) { printError("Item not found."); pause(); return; }
        String name = prompt("New Name [" + item.getItemName() + "]");
        String desc = prompt("New Description [" + item.getDescription() + "]");
        String cat = prompt("New Category [" + item.getCategory() + "]");
        String priceStr = prompt("New Price [" + item.getPrice() + "]");
        double price = priceStr.isEmpty() ? 0 : Double.parseDouble(priceStr);
        foodService.updateMenuItem(vendorId, itemId, name, desc, price, cat.isEmpty() ? null : cat.toUpperCase());
        printSuccess("Item updated.");
        pause();
    }

    private void toggleItemAvailability(String vendorId) {
        FoodVendor vendor = foodService.getVendorById(vendorId);
        if (vendor == null || vendor.getMenu().isEmpty()) { printWarning("No items."); pause(); return; }
        printMenu(vendor);
        String itemId = prompt("Enter Item ID");
        if (foodService.toggleItemAvailability(vendorId, itemId)) printSuccess("Item availability toggled.");
        else printError("Item not found.");
        pause();
    }

    // ===================== VIEW BOOKINGS =====================
    private void viewAllBookings() {
        printSection("ALL BOOKINGS");
        Collection<Booking> bookings = bookingService.getAllBookings();
        if (bookings.isEmpty()) { printWarning("No bookings found."); pause(); return; }
        System.out.printf("  %-8s %-6s %-7s %-5s %-12s %-10s %-12s %-9s%n",
                "BookID", "UserID", "Route", "Seat", "Date", "Price", "Food Cost", "Status");
        printDivider();
        for (Booking b : bookings) {
            System.out.printf("  %-8s %-6s %-7s %-5d %-12s Rs.%-7.2f Rs.%-9.2f %-9s%n",
                    b.getBookingId(), b.getUserId(), b.getRouteId(),
                    b.getSeatNumber(), b.getTravelDate(), b.getTicketPrice(),
                    b.getTotalFoodCost(), b.getStatus());
        }
        printDivider();

        String filter = prompt("\nEnter Booking ID for details (or press Enter to go back)");
        if (!filter.isEmpty()) {
            Booking b = bookingService.getBookingById(filter);
            if (b != null) printBookingDetails(b);
            else printError("Booking not found.");
        }
        pause();
    }

    private void printBookingDetails(Booking b) {
        printDivider();
        System.out.println(BOLD + "  BOOKING DETAILS" + RESET);
        System.out.println("  Booking ID   : " + b.getBookingId());
        System.out.println("  User ID      : " + b.getUserId());
        System.out.println("  Route        : " + b.getRouteId());
        System.out.println("  Bus          : " + b.getBusId());
        System.out.println("  Seat         : " + b.getSeatNumber());
        System.out.println("  Travel Date  : " + b.getTravelDate());
        System.out.println("  Booking Time : " + b.getBookingTime());
        System.out.printf("  Ticket Price : Rs.%.2f%n", b.getTicketPrice());
        System.out.printf("  Food Cost    : Rs.%.2f%n", b.getTotalFoodCost());
        System.out.printf("  Grand Total  : Rs.%.2f%n", b.getGrandTotal());
        System.out.println("  Status       : " + b.getStatus());
        if (!b.getFoodOrders().isEmpty()) {
            System.out.println(YELLOW + "\n  Food Orders:" + RESET);
            for (FoodOrder fo : b.getFoodOrders()) {
                System.out.println("  Order: " + fo.getOrderId() + " | Vendor: " + fo.getVendorId() + " | Stop: " + fo.getStopId());
                for (FoodOrder.OrderItem oi : fo.getItems()) {
                    System.out.println(oi);
                }
                System.out.printf("  Total: Rs.%.2f%n", fo.getTotalCost());
            }
        }
    }

    // ===================== VIEW USERS =====================
    private void viewAllUsers() {
        printSection("ALL USERS");
        Collection<User> users = userService.getAllUsers();
        System.out.printf("  %-6s %-15s %-20s %-25s %-12s %-6s %-8s%n",
                "ID", "Username", "Name", "Email", "Phone", "Role", "Bookings");
        printDivider();
        for (User u : users) {
            System.out.printf("  %-6s %-15s %-20s %-25s %-12s %-6s %-8d%n",
                    u.getUserId(), u.getUsername(), u.getName(), u.getEmail(),
                    u.getPhone(), u.getRole(), u.getBookingIds().size());
        }
        pause();
    }

    // ===================== REVENUE REPORT =====================
    private void revenueReport() {
        printHeader("REVENUE REPORT");
        Collection<Booking> bookings = bookingService.getAllBookings();
        double totalTicketRev = 0, totalFoodRev = 0;
        int confirmed = 0, cancelled = 0;

        for (Booking b : bookings) {
            if (b.getStatus().equals("CONFIRMED")) {
                totalTicketRev += b.getTicketPrice();
                totalFoodRev += b.getTotalFoodCost();
                confirmed++;
            } else {
                cancelled++;
            }
        }

        System.out.println(BOLD + "\n  === SUMMARY ===" + RESET);
        System.out.println("  Total Bookings    : " + bookings.size());
        System.out.println("  Confirmed         : " + confirmed);
        System.out.println("  Cancelled         : " + cancelled);
        System.out.printf("  Ticket Revenue    : Rs.%.2f%n", totalTicketRev);
        System.out.printf("  Food Revenue      : Rs.%.2f%n", totalFoodRev);
        System.out.printf("  Total Revenue     : Rs.%.2f%n", (totalTicketRev + totalFoodRev));

        // Per-route breakdown
        printDivider();
        System.out.println(BOLD + "  ROUTE-WISE REVENUE:" + RESET);
        java.util.Map<String, Double> routeRev = new java.util.LinkedHashMap<>();
        for (Booking b : bookings) {
            if (b.getStatus().equals("CONFIRMED")) {
                routeRev.merge(b.getRouteId(), b.getTicketPrice() + b.getTotalFoodCost(), Double::sum);
            }
        }
        for (var entry : routeRev.entrySet()) {
            Route r = busService.getRouteById(entry.getKey());
            String label = r != null ? r.getSource() + " -> " + r.getDestination() : entry.getKey();
            System.out.printf("  %-30s : Rs.%.2f%n", label, entry.getValue());
        }
        pause();
    }
}
