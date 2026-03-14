package com.ticketsystem.db;

import java.sql.*;

public class SeedData {

    private final DatabaseManager db;

    public SeedData(DatabaseManager db) {
        this.db = db;
    }

    public void seed() {
        try (Connection conn = db.getConnection()) {
            seedUsers(conn);
            seedBuses(conn);
            seedStops(conn);
            seedRoutes(conn);
            seedVendors(conn);
            seedMenuItems(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Seeding failed: " + e.getMessage(), e);
        }
    }

    private void seedUsers(Connection conn) throws SQLException {
        String sql = "INSERT IGNORE INTO users VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            insertUser(ps, "U1000", "admin",  "admin123",  "System Administrator", "admin@busticket.com", "9999999999", "ADMIN");
            insertUser(ps, "U1001", "rahul",  "rahul123",  "Rahul Sharma",         "rahul@email.com",     "9876543210", "USER");
            insertUser(ps, "U1002", "priya",  "priya123",  "Priya Patel",          "priya@email.com",     "9876543211", "USER");
            insertUser(ps, "U1003", "arjun",  "arjun123",  "Arjun Mehta",          "arjun@email.com",     "9876543212", "USER");
        }
        updateCounter(conn, "user", 1004);
    }

    private void insertUser(PreparedStatement ps, String id, String user, String pass,
                            String name, String email, String phone, String role) throws SQLException {
        ps.setString(1, id); ps.setString(2, user); ps.setString(3, pass);
        ps.setString(4, name); ps.setString(5, email); ps.setString(6, phone); ps.setString(7, role);
        ps.executeUpdate();
    }

    private void seedBuses(Connection conn) throws SQLException {
        String sql = "INSERT IGNORE INTO buses VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            insertBus(ps, "B100", "TN01AB1234", "Tamil Nadu Express", "AC",       40, 40, "ACTIVE");
            insertBus(ps, "B101", "KA02CD5678", "Karnataka Volvo",    "SLEEPER",  30, 30, "ACTIVE");
            insertBus(ps, "B102", "MH03EF9012", "Maharashtra Deluxe", "NON-AC",   50, 50, "ACTIVE");
            insertBus(ps, "B103", "AP04GH3456", "Andhra Pradesh Semi","SEMI-SLEEPER",36,36,"ACTIVE");
        }
        updateCounter(conn, "bus", 104);
    }

    private void insertBus(PreparedStatement ps, String id, String num, String name,
                           String type, int total, int avail, String status) throws SQLException {
        ps.setString(1, id); ps.setString(2, num); ps.setString(3, name);
        ps.setString(4, type); ps.setInt(5, total); ps.setInt(6, avail); ps.setString(7, status);
        ps.executeUpdate();
    }

    private void seedStops(Connection conn) throws SQLException {
        String sql = "INSERT IGNORE INTO stops VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            insertStop(ps, "S300", "Chennai Central Bus Stand", "Chennai",   "07:00");
            insertStop(ps, "S301", "Krishnagiri Bus Stop",      "Krishnagiri","09:30");
            insertStop(ps, "S302", "Bangalore Majestic",         "Bangalore", "12:00");
            insertStop(ps, "S303", "Hubli Bus Station",          "Hubli",     "18:00");
            insertStop(ps, "S304", "Mumbai Central Bus Depot",   "Mumbai",    "07:00");
            insertStop(ps, "S305", "Pune Bus Terminal",          "Pune",      "10:30");
            insertStop(ps, "S306", "Hyderabad MGBS",             "Hyderabad", "07:00");
            insertStop(ps, "S307", "Vijayawada Bus Stand",       "Vijayawada","11:00");
        }
        updateCounter(conn, "stop", 308);
    }

    private void insertStop(PreparedStatement ps, String id, String name,
                            String city, String arrival) throws SQLException {
        ps.setString(1, id); ps.setString(2, name); ps.setString(3, city); ps.setString(4, arrival);
        ps.executeUpdate();
    }

    private void seedRoutes(Connection conn) throws SQLException {
        String sqlR = "INSERT IGNORE INTO routes VALUES (?,?,?,?,?,?,?)";
        String sqlRS = "INSERT IGNORE INTO route_stops VALUES (?,?,?)";
        try (PreparedStatement psR = conn.prepareStatement(sqlR);
             PreparedStatement psRS = conn.prepareStatement(sqlRS)) {

            insertRoute(psR, "R200", "Chennai",   "Bangalore", "B100", "07:00", "12:00", 450.00);
            insertRouteStop(psRS, "R200", "S300", 1);
            insertRouteStop(psRS, "R200", "S301", 2);
            insertRouteStop(psRS, "R200", "S302", 3);

            insertRoute(psR, "R201", "Bangalore", "Hubli",     "B101", "14:00", "20:00", 600.00);
            insertRouteStop(psRS, "R201", "S302", 1);
            insertRouteStop(psRS, "R201", "S303", 2);

            insertRoute(psR, "R202", "Mumbai",    "Pune",      "B102", "07:00", "10:30", 300.00);
            insertRouteStop(psRS, "R202", "S304", 1);
            insertRouteStop(psRS, "R202", "S305", 2);

            insertRoute(psR, "R203", "Hyderabad", "Vijayawada","B103", "07:00", "13:00", 380.00);
            insertRouteStop(psRS, "R203", "S306", 1);
            insertRouteStop(psRS, "R203", "S307", 2);
        }
        updateCounter(conn, "route", 204);
    }

    private void insertRoute(PreparedStatement ps, String id, String src, String dst,
                             String busId, String dep, String arr, double price) throws SQLException {
        ps.setString(1, id); ps.setString(2, src); ps.setString(3, dst); ps.setString(4, busId);
        ps.setString(5, dep); ps.setString(6, arr); ps.setDouble(7, price);
        ps.executeUpdate();
    }

    private void insertRouteStop(PreparedStatement ps, String routeId,
                                 String stopId, int order) throws SQLException {
        ps.setString(1, routeId); ps.setString(2, stopId); ps.setInt(3, order);
        ps.executeUpdate();
    }

    private void seedVendors(Connection conn) throws SQLException {
        String sql = "INSERT IGNORE INTO food_vendors VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            insertVendor(ps, "V400", "Saravana Bhavan Express", "S301", "South Indian", true);
            insertVendor(ps, "V401", "MTR Meals Corner",        "S302", "North & South Indian", true);
            insertVendor(ps, "V402", "Mumbai Chaiwala",         "S304", "Snacks & Tea", true);
            insertVendor(ps, "V403", "Pune Tiffin House",       "S305", "Maharashtrian", true);
            insertVendor(ps, "V404", "Hyderabad Biryani Point", "S306", "Hyderabadi", true);
        }
        updateCounter(conn, "vendor", 405);
    }

    private void insertVendor(PreparedStatement ps, String id, String name,
                              String stopId, String cuisine, boolean open) throws SQLException {
        ps.setString(1, id); ps.setString(2, name); ps.setString(3, stopId);
        ps.setString(4, cuisine); ps.setBoolean(5, open);
        ps.executeUpdate();
    }

    private void seedMenuItems(Connection conn) throws SQLException {
        String sql = "INSERT IGNORE INTO food_items VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Saravana Bhavan Express (V400)
            insertItem(ps, "I700", "V400", "Idli (2 pcs)",    "Soft idlis with sambar & chutney",    40.0,  "VEG",      true);
            insertItem(ps, "I701", "V400", "Masala Dosa",     "Crispy dosa with potato filling",     60.0,  "VEG",      true);
            insertItem(ps, "I702", "V400", "Sambar Vada",     "Crunchy vada soaked in sambar",       50.0,  "VEG",      true);
            insertItem(ps, "I703", "V400", "Filter Coffee",   "Authentic South Indian coffee",       25.0,  "BEVERAGE", true);
            insertItem(ps, "I704", "V400", "Coconut Water",   "Fresh tender coconut water",          30.0,  "BEVERAGE", true);

            // MTR Meals Corner (V401)
            insertItem(ps, "I705", "V401", "Veg Meals (Full)","Rice, dal, sabzi, roti, papad",      120.0, "VEG",      true);
            insertItem(ps, "I706", "V401", "Chicken Biryani", "Aromatic biryani with raita",        180.0, "NON-VEG",  true);
            insertItem(ps, "I707", "V401", "Veg Pulao",       "Mixed vegetable pulao",              100.0, "VEG",      true);
            insertItem(ps, "I708", "V401", "Sweet Lassi",     "Chilled sweet lassi",                 45.0, "BEVERAGE", true);
            insertItem(ps, "I709", "V401", "Masala Buttermilk","Spiced buttermilk",                  30.0, "BEVERAGE", true);

            // Mumbai Chaiwala (V402)
            insertItem(ps, "I710", "V402", "Cutting Chai",    "Mumbai style masala tea",             15.0, "BEVERAGE", true);
            insertItem(ps, "I711", "V402", "Vada Pav",        "Mumbai's iconic street burger",       25.0, "VEG",      true);
            insertItem(ps, "I712", "V402", "Samosa (2 pcs)",  "Crispy potato samosa",               30.0, "VEG",      true);
            insertItem(ps, "I713", "V402", "Bhel Puri",       "Tangy puffed rice snack",            40.0, "SNACK",    true);
            insertItem(ps, "I714", "V402", "Pav Bhaji",       "Spiced vegetables with bread",       80.0, "VEG",      true);

            // Pune Tiffin House (V403)
            insertItem(ps, "I715", "V403", "Poha",            "Flattened rice with vegetables",     35.0, "VEG",      true);
            insertItem(ps, "I716", "V403", "Misal Pav",       "Spicy sprout curry with bread",      60.0, "VEG",      true);
            insertItem(ps, "I717", "V403", "Egg Bhurji",      "Scrambled eggs with spices",         70.0, "NON-VEG",  true);
            insertItem(ps, "I718", "V403", "Cold Coffee",     "Chilled coffee with milk",           55.0, "BEVERAGE", true);

            // Hyderabad Biryani Point (V404)
            insertItem(ps, "I719", "V404", "Hyderabadi Biryani","Dum cooked biryani with mirchi ka salan",200.0,"NON-VEG",true);
            insertItem(ps, "I720", "V404", "Veg Biryani",     "Fragrant vegetable biryani",        150.0, "VEG",      true);
            insertItem(ps, "I721", "V404", "Irani Chai",      "Traditional Irani style tea",         20.0, "BEVERAGE", true);
            insertItem(ps, "I722", "V404", "Double Ka Meetha","Hyderabadi bread pudding dessert",    60.0, "SNACK",    true);
        }
        updateCounter(conn, "item", 723);
    }

    private void insertItem(PreparedStatement ps, String id, String vendorId, String name,
                            String desc, double price, String cat, boolean avail) throws SQLException {
        ps.setString(1, id); ps.setString(2, vendorId); ps.setString(3, name);
        ps.setString(4, desc); ps.setDouble(5, price); ps.setString(6, cat); ps.setBoolean(7, avail);
        ps.executeUpdate();
    }

    private void updateCounter(Connection conn, String name, int value) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE id_counters SET counter_value = ? WHERE counter_name = ? AND counter_value < ?")) {
            ps.setInt(1, value); ps.setString(2, name); ps.setInt(3, value);
            ps.executeUpdate();
        }
    }
}
