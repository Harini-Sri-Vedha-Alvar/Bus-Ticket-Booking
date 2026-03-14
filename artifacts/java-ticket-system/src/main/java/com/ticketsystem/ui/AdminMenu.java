package com.ticketsystem.ui;

import com.ticketsystem.db.DatabaseManager;
import com.ticketsystem.model.*;
import com.ticketsystem.service.*;

import java.util.List;

import static com.ticketsystem.util.ConsoleUtils.*;

public class AdminMenu {
    private final BusService busService;
    private final FoodService foodService;
    private final BookingService bookingService;
    private final UserService userService;
    private final User admin;

    public AdminMenu(DatabaseManager db, User admin) {
        this.busService = new BusService(db);
        this.foodService = new FoodService(db);
        this.bookingService = new BookingService(db);
        this.userService = new UserService(db);
        this.admin = admin;
    }

    public void show() {
        while (true) {
            printHeader("ADMIN DASHBOARD");
            System.out.println(GREEN + "  Logged in as: " + admin.getName() + " [ADMIN]" + RESET);
            printDivider();
            printMenuItem(1, "Manage Buses");
            printMenuItem(2, "Manage Routes");
            printMenuItem(3, "Manage Bus Stops");
            printMenuItem(4, "Manage Food Vendors & Menus");
            printMenuItem(5, "View All Bookings");
            printMenuItem(6, "View All Users");
            printMenuItem(7, "Revenue Report");
            printMenuItem(0, "Logout");
            printDivider();
            switch (prompt("Select option")) {
                case "1" -> manageBuses();
                case "2" -> manageRoutes();
                case "3" -> manageStops();
                case "4" -> manageVendors();
                case "5" -> viewAllBookings();
                case "6" -> viewAllUsers();
                case "7" -> revenueReport();
                case "0" -> { printInfo("Logging out..."); return; }
                default  -> printError("Invalid option.");
            }
        }
    }

    // ===================== BUSES =====================
    private void manageBuses() {
        while (true) {
            printHeader("BUS MANAGEMENT");
            printMenuItem(1, "View All Buses");
            printMenuItem(2, "Add New Bus");
            printMenuItem(3, "Update Bus Details");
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
                default  -> printError("Invalid option.");
            }
        }
    }

    private void listBuses() {
        printSection("ALL BUSES");
        List<Bus> buses = busService.getAllBuses();
        if (buses.isEmpty()) { printWarning("No buses found."); pause(); return; }
        System.out.printf("  %-6s %-14s %-24s %-14s %5s %5s  %-8s%n",
                "ID", "Bus No.", "Name", "Type", "Total", "Avail", "Status");
        printDivider();
        for (Bus b : buses) {
            System.out.printf("  %-6s %-14s %-24s %-14s %5d %5d  %-8s%n",
                    b.getBusId(), b.getBusNumber(), b.getBusName(), b.getType(),
                    b.getTotalSeats(), b.getAvailableSeats(), b.getStatus());
        }
        pause();
    }

    private void addBus() {
        printSection("ADD NEW BUS");
        String busNo = prompt("Bus Number (e.g. TN01AB1234)");
        String busName = prompt("Bus Name");
        System.out.println("  Types: AC / NON-AC / SLEEPER / SEMI-SLEEPER");
        String type = prompt("Bus Type").toUpperCase();
        int seats = promptInt("Total Seats");
        Bus bus = busService.addBus(busNo, busName, type, seats);
        printSuccess("Bus added: " + bus.getBusId() + " - " + bus.getBusName());
        pause();
    }

    private void updateBus() {
        listBuses();
        String busId = prompt("Enter Bus ID to update");
        Bus bus = busService.getBusById(busId);
        if (bus == null) { printError("Bus not found."); pause(); return; }
        System.out.println(BLUE + "  Current: " + bus + RESET);
        System.out.println("  (Leave blank to keep current value)");
        String busNo   = prompt("New Bus Number  [" + bus.getBusNumber() + "]");
        String busName = prompt("New Bus Name    [" + bus.getBusName() + "]");
        String type    = prompt("New Type        [" + bus.getType() + "]");
        String seatsStr = prompt("New Total Seats [" + bus.getTotalSeats() + "]");
        int seats = seatsStr.isEmpty() ? 0 : Integer.parseInt(seatsStr);
        if (busService.updateBus(busId, busNo, busName, type.isEmpty() ? null : type.toUpperCase(), seats))
            printSuccess("Bus updated.");
        else printError("Update failed.");
        pause();
    }

    private void toggleBusStatus() {
        listBuses();
        String busId = prompt("Enter Bus ID to toggle");
        if (busService.toggleBusStatus(busId)) printSuccess("Status toggled.");
        else printError("Bus not found.");
        pause();
    }

    private void removeBus() {
        listBuses();
        String busId = prompt("Enter Bus ID to remove");
        if (confirm("Remove bus " + busId + "? This cannot be undone.")) {
            if (busService.removeBus(busId)) printSuccess("Bus removed.");
            else printError("Failed (check if bus has existing bookings).");
        }
        pause();
    }

    // ===================== ROUTES =====================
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
                default  -> printError("Invalid option.");
            }
        }
    }

    private void listRoutes() {
        printSection("ALL ROUTES");
        List<Route> routes = busService.getAllRoutes();
        if (routes.isEmpty()) { printWarning("No routes found."); pause(); return; }
        System.out.printf("  %-6s %-14s %-14s %-6s %-7s %-7s %8s  %s%n",
                "ID", "Source", "Dest", "Bus", "Dep", "Arr", "Price", "Stops");
        printDivider();
        for (Route r : routes) {
            System.out.printf("  %-6s %-14s %-14s %-6s %-7s %-7s  Rs.%-5.0f %d%n",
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
        String dest   = prompt("Destination City");
        String dep    = prompt("Departure Time (HH:MM)");
        String arr    = prompt("Arrival Time (HH:MM)");
        double price  = promptDouble("Base Price (Rs.)");
        Route route   = busService.addRoute(source, dest, busId, dep, arr, price);
        printSuccess("Route added: " + route.getRouteId());
        if (confirm("Add stops to this route now?")) {
            addStopsLoop(route.getRouteId());
        }
        pause();
    }

    private void addStopsLoop(String routeId) {
        while (true) {
            listStops();
            String stopId = prompt("Enter Stop ID to add (or 0 to finish)");
            if (stopId.equals("0")) break;
            if (busService.addStopToRoute(routeId, stopId)) printSuccess("Stop added.");
            else printError("Stop not found.");
        }
    }

    private void updateRoute() {
        listRoutes();
        String routeId = prompt("Enter Route ID to update");
        Route route = busService.getRouteById(routeId);
        if (route == null) { printError("Route not found."); pause(); return; }
        System.out.println("  (Leave blank to keep current value)");
        String source  = prompt("New Source      [" + route.getSource() + "]");
        String dest    = prompt("New Destination [" + route.getDestination() + "]");
        String busId   = prompt("New Bus ID      [" + route.getBusId() + "]");
        String dep     = prompt("New Departure   [" + route.getDepartureTime() + "]");
        String arr     = prompt("New Arrival     [" + route.getArrivalTime() + "]");
        String prStr   = prompt("New Price       [" + route.getBasePrice() + "]");
        double price   = prStr.isEmpty() ? 0 : Double.parseDouble(prStr);
        if (busService.updateRoute(routeId, source, dest, busId, dep, arr, price))
            printSuccess("Route updated.");
        else printError("Update failed.");
        pause();
    }

    private void addStopToRoute() {
        listRoutes();
        String routeId = prompt("Route ID");
        listStops();
        String stopId = prompt("Stop ID to add");
        if (busService.addStopToRoute(routeId, stopId)) printSuccess("Stop added.");
        else printError("Failed.");
        pause();
    }

    private void removeRoute() {
        listRoutes();
        String routeId = prompt("Route ID to remove");
        if (confirm("Remove route " + routeId + "?")) {
            if (busService.removeRoute(routeId)) printSuccess("Route removed.");
            else printError("Failed (may have existing bookings).");
        }
        pause();
    }

    // ===================== STOPS =====================
    private void manageStops() {
        while (true) {
            printHeader("BUS STOP MANAGEMENT");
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
                default  -> printError("Invalid option.");
            }
        }
    }

    private void listStops() {
        printSection("ALL BUS STOPS");
        List<Stop> stops = busService.getAllStops();
        if (stops.isEmpty()) { printWarning("No stops found."); pause(); return; }
        System.out.printf("  %-6s %-30s %-16s %-8s%n", "ID", "Stop Name", "City", "Est.Arrival");
        printDivider();
        for (Stop s : stops) {
            System.out.printf("  %-6s %-30s %-16s %-8s%n",
                    s.getStopId(), s.getStopName(), s.getCity(), s.getArrivalTime());
        }
        pause();
    }

    private void addStop() {
        printSection("ADD NEW STOP");
        String name    = prompt("Stop Name");
        String city    = prompt("City");
        String arrival = prompt("Scheduled Arrival Time (HH:MM)");
        Stop stop = busService.addStop(name, city, arrival);
        printSuccess("Stop added: " + stop.getStopId() + " - " + stop.getStopName());
        pause();
    }

    private void updateStop() {
        listStops();
        String stopId = prompt("Stop ID to update");
        Stop stop = busService.getStopById(stopId);
        if (stop == null) { printError("Stop not found."); pause(); return; }
        System.out.println("  (Leave blank to keep current value)");
        String name    = prompt("New Name    [" + stop.getStopName() + "]");
        String city    = prompt("New City    [" + stop.getCity() + "]");
        String arrival = prompt("New Arrival [" + stop.getArrivalTime() + "]");
        if (busService.updateStop(stopId, name, city, arrival)) printSuccess("Stop updated.");
        else printError("Update failed.");
        pause();
    }

    // ===================== VENDORS =====================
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
                default  -> printError("Invalid option.");
            }
        }
    }

    private void listVendors() {
        printSection("ALL FOOD VENDORS");
        List<FoodVendor> vendors = foodService.getAllVendors();
        if (vendors.isEmpty()) { printWarning("No vendors found."); pause(); return; }
        System.out.printf("  %-6s %-26s %-6s %-20s %-6s %-6s%n",
                "ID", "Name", "Stop", "Cuisine", "Items", "Status");
        printDivider();
        for (FoodVendor v : vendors) {
            System.out.printf("  %-6s %-26s %-6s %-20s %-6d %-6s%n",
                    v.getVendorId(), v.getVendorName(), v.getStopId(),
                    v.getCuisineType(), v.getMenu().size(), v.isOpen() ? "OPEN" : "CLOSED");
        }
        pause();
    }

    private void addVendor() {
        printSection("ADD NEW VENDOR");
        listStops();
        String stopId = prompt("Stop ID for this vendor");
        if (busService.getStopById(stopId) == null) { printError("Stop not found."); pause(); return; }
        String name    = prompt("Vendor Name");
        String cuisine = prompt("Cuisine Type");
        FoodVendor v = foodService.addVendor(name, stopId, cuisine);
        printSuccess("Vendor added: " + v.getVendorId() + " - " + v.getVendorName());
        pause();
    }

    private void updateVendor() {
        listVendors();
        String vendorId = prompt("Vendor ID to update");
        FoodVendor v = foodService.getVendorById(vendorId);
        if (v == null) { printError("Vendor not found."); pause(); return; }
        System.out.println("  (Leave blank to keep current value)");
        String name    = prompt("New Name    [" + v.getVendorName() + "]");
        String cuisine = prompt("New Cuisine [" + v.getCuisineType() + "]");
        if (foodService.updateVendor(vendorId, name, cuisine)) printSuccess("Vendor updated.");
        else printError("Update failed.");
        pause();
    }

    private void toggleVendorStatus() {
        listVendors();
        String vendorId = prompt("Vendor ID to toggle");
        if (foodService.toggleVendorStatus(vendorId)) printSuccess("Status toggled.");
        else printError("Vendor not found.");
        pause();
    }

    private void manageMenu() {
        listVendors();
        String vendorId = prompt("Vendor ID to manage menu");
        FoodVendor vendor = foodService.getVendorById(vendorId);
        if (vendor == null) { printError("Vendor not found."); pause(); return; }

        while (true) {
            printSection("MENU: " + vendor.getVendorName());
            printMenuItem(1, "View Menu");
            printMenuItem(2, "Add Menu Item");
            printMenuItem(3, "Update Menu Item");
            printMenuItem(4, "Toggle Item Availability");
            printMenuItem(0, "Back");
            printDivider();
            switch (prompt("Select option")) {
                case "1" -> printMenuItems(vendor);
                case "2" -> addMenuItem(vendorId);
                case "3" -> updateMenuItem(vendorId);
                case "4" -> toggleItemAvailability(vendorId);
                case "0" -> { return; }
                default  -> printError("Invalid option.");
            }
            vendor = foodService.getVendorById(vendorId); // refresh
        }
    }

    private void printMenuItems(FoodVendor v) {
        System.out.println(YELLOW + "\n  " + v.getVendorName() + " | " + v.getCuisineType() + RESET);
        printDivider();
        if (v.getMenu().isEmpty()) { printWarning("Menu is empty."); pause(); return; }
        System.out.printf("  %-8s %-26s %-12s %-10s %-12s%n", "ID", "Item", "Category", "Price", "Status");
        printDivider();
        for (FoodItem item : v.getMenu()) {
            System.out.printf("  %-8s %-26s %-12s Rs.%-7.2f %-12s%n",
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
        printSuccess("Item added: " + item.getItemId() + " - " + item.getItemName());
        pause();
    }

    private void updateMenuItem(String vendorId) {
        FoodVendor v = foodService.getVendorById(vendorId);
        if (v == null || v.getMenu().isEmpty()) { printWarning("No items to update."); pause(); return; }
        printMenuItems(v);
        String itemId = prompt("Item ID to update");
        FoodItem item = v.getMenuItemById(itemId);
        if (item == null) { printError("Item not found."); pause(); return; }
        System.out.println("  (Leave blank to keep current value)");
        String name  = prompt("New Name [" + item.getItemName() + "]");
        String desc  = prompt("New Desc [" + item.getDescription() + "]");
        String cat   = prompt("New Cat  [" + item.getCategory() + "]");
        String prStr = prompt("New Price[" + item.getPrice() + "]");
        double price = prStr.isEmpty() ? 0 : Double.parseDouble(prStr);
        if (foodService.updateMenuItem(itemId, name, desc, price, cat.isEmpty() ? null : cat.toUpperCase()))
            printSuccess("Item updated.");
        else printError("Update failed.");
        pause();
    }

    private void toggleItemAvailability(String vendorId) {
        FoodVendor v = foodService.getVendorById(vendorId);
        if (v == null || v.getMenu().isEmpty()) { printWarning("No items."); pause(); return; }
        printMenuItems(v);
        String itemId = prompt("Item ID to toggle");
        if (foodService.toggleItemAvailability(itemId)) printSuccess("Availability toggled.");
        else printError("Item not found.");
        pause();
    }

    // ===================== BOOKINGS =====================
    private void viewAllBookings() {
        printSection("ALL BOOKINGS");
        List<Booking> bookings = bookingService.getAllBookings();
        if (bookings.isEmpty()) { printWarning("No bookings found."); pause(); return; }
        System.out.printf("  %-8s %-7s %-7s %4s %-12s %9s %9s %-10s%n",
                "BookID", "User", "Route", "Seat", "Date", "Ticket", "Food", "Status");
        printDivider();
        for (Booking b : bookings) {
            System.out.printf("  %-8s %-7s %-7s %4d %-12s Rs.%-6.0f Rs.%-6.0f %-10s%n",
                    b.getBookingId(), b.getUserId(), b.getRouteId(), b.getSeatNumber(),
                    b.getTravelDate(), b.getTicketPrice(), b.getTotalFoodCost(), b.getStatus());
        }
        printDivider();
        String id = prompt("Enter Booking ID for full details (or Enter to go back)");
        if (!id.isEmpty()) {
            Booking b = bookingService.getBookingById(id);
            if (b != null) printBookingDetail(b);
            else printError("Booking not found.");
        }
        pause();
    }

    private void printBookingDetail(Booking b) {
        Route r = busService.getRouteById(b.getRouteId());
        Bus bus = busService.getBusById(b.getBusId());
        printDivider();
        System.out.println(BOLD + "  BOOKING DETAIL" + RESET);
        System.out.println("  Booking ID   : " + b.getBookingId());
        System.out.println("  User         : " + b.getUserId());
        if (r != null)   System.out.println("  Route        : " + r.getSource() + " -> " + r.getDestination());
        if (bus != null) System.out.println("  Bus          : " + bus.getBusName() + " (" + bus.getType() + ")");
        System.out.println("  Seat No.     : " + b.getSeatNumber());
        System.out.println("  Travel Date  : " + b.getTravelDate());
        System.out.println("  Booking Time : " + b.getBookingTime());
        System.out.printf("  Ticket Price : Rs.%.2f%n", b.getTicketPrice());
        System.out.printf("  Food Cost    : Rs.%.2f%n", b.getTotalFoodCost());
        System.out.printf("  Grand Total  : Rs.%.2f%n", b.getGrandTotal());
        System.out.println("  Status       : " + b.getStatus());
        if (!b.getFoodOrders().isEmpty()) {
            System.out.println(YELLOW + "\n  Food Orders:" + RESET);
            for (FoodOrder fo : b.getFoodOrders()) {
                FoodVendor v = foodService.getVendorById(fo.getVendorId());
                System.out.println("  Order: " + fo.getOrderId() +
                        " | Vendor: " + (v != null ? v.getVendorName() : fo.getVendorId()));
                for (FoodOrder.OrderItem oi : fo.getItems()) System.out.println(oi);
                System.out.printf("  Subtotal: Rs.%.2f%n", fo.getTotalCost());
            }
        }
    }

    // ===================== USERS =====================
    private void viewAllUsers() {
        printSection("ALL REGISTERED USERS");
        List<User> users = userService.getAllUsers();
        System.out.printf("  %-7s %-14s %-22s %-25s %-12s %-6s%n",
                "ID", "Username", "Name", "Email", "Phone", "Role");
        printDivider();
        for (User u : users) {
            System.out.printf("  %-7s %-14s %-22s %-25s %-12s %-6s%n",
                    u.getUserId(), u.getUsername(), u.getName(), u.getEmail(),
                    u.getPhone(), u.getRole());
        }
        pause();
    }

    // ===================== REVENUE =====================
    private void revenueReport() {
        printHeader("REVENUE REPORT");
        List<Booking> bookings = bookingService.getAllBookings();
        double totalTicket = 0, totalFood = 0;
        int confirmed = 0, cancelled = 0;

        java.util.Map<String, double[]> routeRev = new java.util.LinkedHashMap<>();

        for (Booking b : bookings) {
            if (b.getStatus().equals("CONFIRMED")) {
                totalTicket += b.getTicketPrice();
                totalFood   += b.getTotalFoodCost();
                confirmed++;
                routeRev.computeIfAbsent(b.getRouteId(), k -> new double[2]);
                routeRev.get(b.getRouteId())[0] += b.getTicketPrice();
                routeRev.get(b.getRouteId())[1] += b.getTotalFoodCost();
            } else { cancelled++; }
        }

        System.out.println(BOLD + "\n  ===== SUMMARY =====" + RESET);
        System.out.printf("  Total Bookings   : %d (Confirmed: %d | Cancelled: %d)%n",
                bookings.size(), confirmed, cancelled);
        System.out.printf("  Ticket Revenue   : Rs.%.2f%n", totalTicket);
        System.out.printf("  Food Revenue     : Rs.%.2f%n", totalFood);
        System.out.printf("  Total Revenue    : Rs.%.2f%n", totalTicket + totalFood);

        if (!routeRev.isEmpty()) {
            printDivider();
            System.out.println(BOLD + "  ROUTE-WISE BREAKDOWN:" + RESET);
            System.out.printf("  %-30s %10s %10s %12s%n", "Route", "Tickets", "Food", "Total");
            printDivider();
            for (var entry : routeRev.entrySet()) {
                Route r = busService.getRouteById(entry.getKey());
                String label = r != null ? r.getSource() + " -> " + r.getDestination() : entry.getKey();
                double[] rev = entry.getValue();
                System.out.printf("  %-30s Rs.%-7.0f Rs.%-7.0f Rs.%.0f%n",
                        label, rev[0], rev[1], rev[0] + rev[1]);
            }
        }
        pause();
    }
}
