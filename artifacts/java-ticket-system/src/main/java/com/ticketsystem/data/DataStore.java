package com.ticketsystem.data;

import com.ticketsystem.model.*;
import com.ticketsystem.util.IdGenerator;

import java.io.*;
import java.util.*;

public class DataStore {

    private static final String DATA_DIR = "data";
    private static final String USERS_FILE    = DATA_DIR + "/users.dat";
    private static final String BUSES_FILE    = DATA_DIR + "/buses.dat";
    private static final String ROUTES_FILE   = DATA_DIR + "/routes.dat";
    private static final String STOPS_FILE    = DATA_DIR + "/stops.dat";
    private static final String VENDORS_FILE  = DATA_DIR + "/vendors.dat";
    private static final String BOOKINGS_FILE = DATA_DIR + "/bookings.dat";

    private Map<String, User>       users    = new LinkedHashMap<>();
    private Map<String, Bus>        buses    = new LinkedHashMap<>();
    private Map<String, Route>      routes   = new LinkedHashMap<>();
    private Map<String, Stop>       stops    = new LinkedHashMap<>();
    private Map<String, FoodVendor> vendors  = new LinkedHashMap<>();
    private Map<String, Booking>    bookings = new LinkedHashMap<>();

    public DataStore() {
        new File(DATA_DIR).mkdirs();
        load();
        if (users.isEmpty()) {
            seedData();
        }
    }

    // ==================== USERS ====================
    public void addUser(User user) {
        users.put(user.getUserId(), user);
        save();
    }

    public User getUserById(String id) { return users.get(id); }

    public User getUserByUsername(String username) {
        return users.values().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst().orElse(null);
    }

    public Collection<User> getAllUsers() { return users.values(); }

    // ==================== BUSES ====================
    public void addBus(Bus bus) {
        buses.put(bus.getBusId(), bus);
        save();
    }

    public Bus getBusById(String id) { return buses.get(id); }
    public Collection<Bus> getAllBuses() { return buses.values(); }

    public void updateBus(Bus bus) {
        buses.put(bus.getBusId(), bus);
        save();
    }

    public void removeBus(String busId) {
        buses.remove(busId);
        save();
    }

    // ==================== ROUTES ====================
    public void addRoute(Route route) {
        routes.put(route.getRouteId(), route);
        save();
    }

    public Route getRouteById(String id) { return routes.get(id); }
    public Collection<Route> getAllRoutes() { return routes.values(); }

    public List<Route> searchRoutes(String source, String destination) {
        List<Route> result = new ArrayList<>();
        for (Route r : routes.values()) {
            if (r.getSource().equalsIgnoreCase(source) &&
                r.getDestination().equalsIgnoreCase(destination)) {
                result.add(r);
            }
        }
        return result;
    }

    public void updateRoute(Route route) {
        routes.put(route.getRouteId(), route);
        save();
    }

    public void removeRoute(String routeId) {
        routes.remove(routeId);
        save();
    }

    // ==================== STOPS ====================
    public void addStop(Stop stop) {
        stops.put(stop.getStopId(), stop);
        save();
    }

    public Stop getStopById(String id) { return stops.get(id); }
    public Collection<Stop> getAllStops() { return stops.values(); }

    public void updateStop(Stop stop) {
        stops.put(stop.getStopId(), stop);
        save();
    }

    public void removeStop(String stopId) {
        stops.remove(stopId);
        save();
    }

    // ==================== VENDORS ====================
    public void addVendor(FoodVendor vendor) {
        vendors.put(vendor.getVendorId(), vendor);
        save();
    }

    public FoodVendor getVendorById(String id) { return vendors.get(id); }
    public Collection<FoodVendor> getAllVendors() { return vendors.values(); }

    public List<FoodVendor> getVendorsByStop(String stopId) {
        List<FoodVendor> result = new ArrayList<>();
        for (FoodVendor v : vendors.values()) {
            if (v.getStopId().equals(stopId)) {
                result.add(v);
            }
        }
        return result;
    }

    public void updateVendor(FoodVendor vendor) {
        vendors.put(vendor.getVendorId(), vendor);
        save();
    }

    // ==================== BOOKINGS ====================
    public void addBooking(Booking booking) {
        bookings.put(booking.getBookingId(), booking);
        save();
    }

    public Booking getBookingById(String id) { return bookings.get(id); }
    public Collection<Booking> getAllBookings() { return bookings.values(); }

    public List<Booking> getBookingsByUser(String userId) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings.values()) {
            if (b.getUserId().equals(userId)) {
                result.add(b);
            }
        }
        return result;
    }

    public void updateBooking(Booking booking) {
        bookings.put(booking.getBookingId(), booking);
        save();
    }

    // ==================== PERSISTENCE ====================
    @SuppressWarnings("unchecked")
    private void load() {
        users    = (Map<String, User>)       loadObject(USERS_FILE,    new LinkedHashMap<>());
        buses    = (Map<String, Bus>)        loadObject(BUSES_FILE,    new LinkedHashMap<>());
        routes   = (Map<String, Route>)      loadObject(ROUTES_FILE,   new LinkedHashMap<>());
        stops    = (Map<String, Stop>)       loadObject(STOPS_FILE,    new LinkedHashMap<>());
        vendors  = (Map<String, FoodVendor>) loadObject(VENDORS_FILE,  new LinkedHashMap<>());
        bookings = (Map<String, Booking>)    loadObject(BOOKINGS_FILE, new LinkedHashMap<>());

        // Sync ID counters from loaded data
        syncCounters();
    }

    private Object loadObject(String filePath, Object defaultValue) {
        File file = new File(filePath);
        if (!file.exists()) return defaultValue;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return ois.readObject();
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private void syncCounters() {
        users.keySet().stream()
            .map(k -> Integer.parseInt(k.substring(1)))
            .max(Integer::compare)
            .ifPresent(max -> IdGenerator.setUserCounter(max + 1));
        buses.keySet().stream()
            .map(k -> Integer.parseInt(k.substring(1)))
            .max(Integer::compare)
            .ifPresent(max -> IdGenerator.setBusCounter(max + 1));
        routes.keySet().stream()
            .map(k -> Integer.parseInt(k.substring(1)))
            .max(Integer::compare)
            .ifPresent(max -> IdGenerator.setRouteCounter(max + 1));
        stops.keySet().stream()
            .map(k -> Integer.parseInt(k.substring(1)))
            .max(Integer::compare)
            .ifPresent(max -> IdGenerator.setStopCounter(max + 1));
        vendors.keySet().stream()
            .map(k -> Integer.parseInt(k.substring(1)))
            .max(Integer::compare)
            .ifPresent(max -> IdGenerator.setVendorCounter(max + 1));
        bookings.keySet().stream()
            .map(k -> Integer.parseInt(k.substring(2)))
            .max(Integer::compare)
            .ifPresent(max -> IdGenerator.setBookingCounter(max + 1));
    }

    public void save() {
        saveObject(USERS_FILE,    users);
        saveObject(BUSES_FILE,    buses);
        saveObject(ROUTES_FILE,   routes);
        saveObject(STOPS_FILE,    stops);
        saveObject(VENDORS_FILE,  vendors);
        saveObject(BOOKINGS_FILE, bookings);
    }

    private void saveObject(String filePath, Object obj) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(obj);
        } catch (Exception e) {
            System.err.println("Warning: Could not save " + filePath + ": " + e.getMessage());
        }
    }

    // ==================== SEED DATA ====================
    private void seedData() {
        // Admin user
        User admin = new User(IdGenerator.nextUserId(), "admin", "admin123",
                "System Administrator", "admin@busticket.com", "9999999999", "ADMIN");
        addUser(admin);

        // Sample regular users
        User user1 = new User(IdGenerator.nextUserId(), "rahul", "rahul123",
                "Rahul Sharma", "rahul@email.com", "9876543210", "USER");
        User user2 = new User(IdGenerator.nextUserId(), "priya", "priya123",
                "Priya Patel", "priya@email.com", "9876543211", "USER");
        addUser(user1);
        addUser(user2);

        // Buses
        Bus bus1 = new Bus(IdGenerator.nextBusId(), "TN01AB1234", "Tamil Nadu Express", "AC", 40);
        Bus bus2 = new Bus(IdGenerator.nextBusId(), "KA02CD5678", "Karnataka Volvo", "SLEEPER", 30);
        Bus bus3 = new Bus(IdGenerator.nextBusId(), "MH03EF9012", "Maharashtra Deluxe", "NON-AC", 50);
        addBus(bus1); addBus(bus2); addBus(bus3);

        // Stops
        Stop stop1 = new Stop(IdGenerator.nextStopId(), "Chennai Central Bus Stand", "Chennai", "07:00");
        Stop stop2 = new Stop(IdGenerator.nextStopId(), "Krishnagiri Bus Stop", "Krishnagiri", "09:30");
        Stop stop3 = new Stop(IdGenerator.nextStopId(), "Bangalore Majestic", "Bangalore", "12:00");
        Stop stop4 = new Stop(IdGenerator.nextStopId(), "Hubli Bus Station", "Hubli", "16:00");
        Stop stop5 = new Stop(IdGenerator.nextStopId(), "Mumbai Central", "Mumbai", "07:00");
        Stop stop6 = new Stop(IdGenerator.nextStopId(), "Pune Bus Station", "Pune", "10:30");
        addStop(stop1); addStop(stop2); addStop(stop3);
        addStop(stop4); addStop(stop5); addStop(stop6);

        // Routes
        Route route1 = new Route(IdGenerator.nextRouteId(), "Chennai", "Bangalore",
                bus1.getBusId(), "07:00", "12:00", 450.00);
        route1.addStop(stop1.getStopId());
        route1.addStop(stop2.getStopId());
        route1.addStop(stop3.getStopId());
        addRoute(route1);

        Route route2 = new Route(IdGenerator.nextRouteId(), "Bangalore", "Hubli",
                bus2.getBusId(), "14:00", "20:00", 600.00);
        route2.addStop(stop3.getStopId());
        route2.addStop(stop4.getStopId());
        addRoute(route2);

        Route route3 = new Route(IdGenerator.nextRouteId(), "Mumbai", "Pune",
                bus3.getBusId(), "07:00", "10:30", 300.00);
        route3.addStop(stop5.getStopId());
        route3.addStop(stop6.getStopId());
        addRoute(route3);

        // Food Vendors at stops
        FoodVendor vendor1 = new FoodVendor(IdGenerator.nextVendorId(), "Saravana Bhavan Express",
                stop2.getStopId(), "South Indian");
        vendor1.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Idli (2 pcs)", "Soft idlis with sambar & chutney", 40.0, "VEG"));
        vendor1.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Masala Dosa", "Crispy dosa with potato filling", 60.0, "VEG"));
        vendor1.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Sambar Vada", "Crunchy vada soaked in sambar", 50.0, "VEG"));
        vendor1.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Filter Coffee", "Authentic South Indian coffee", 25.0, "BEVERAGE"));
        vendor1.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Coconut Water", "Fresh tender coconut water", 30.0, "BEVERAGE"));
        addVendor(vendor1);
        stop2.addVendor(vendor1.getVendorId());
        updateStop(stop2);

        FoodVendor vendor2 = new FoodVendor(IdGenerator.nextVendorId(), "MTR Meals Corner",
                stop3.getStopId(), "North & South Indian");
        vendor2.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Meals (Full)", "Rice, dal, sabzi, roti, papad", 120.0, "VEG"));
        vendor2.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Chicken Biryani", "Aromatic biryani with raita", 180.0, "NON-VEG"));
        vendor2.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Veg Pulao", "Mixed vegetable pulao", 100.0, "VEG"));
        vendor2.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Lassi", "Sweet/Salted lassi", 45.0, "BEVERAGE"));
        vendor2.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Lays Chips", "Assorted flavors", 20.0, "SNACK"));
        addVendor(vendor2);
        stop3.addVendor(vendor2.getVendorId());
        updateStop(stop3);

        FoodVendor vendor3 = new FoodVendor(IdGenerator.nextVendorId(), "Mumbai Chaiwala",
                stop5.getStopId(), "Snacks & Tea");
        vendor3.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Cutting Chai", "Mumbai style masala tea", 15.0, "BEVERAGE"));
        vendor3.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Vada Pav", "Mumbai's street burger", 25.0, "VEG"));
        vendor3.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Samosa (2 pcs)", "Crispy potato samosa", 30.0, "VEG"));
        vendor3.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Bhel Puri", "Tangy puffed rice snack", 40.0, "SNACK"));
        vendor3.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Pav Bhaji", "Spiced vegetable with bread", 80.0, "VEG"));
        addVendor(vendor3);
        stop5.addVendor(vendor3.getVendorId());
        updateStop(stop5);

        FoodVendor vendor4 = new FoodVendor(IdGenerator.nextVendorId(), "Pune Tiffin House",
                stop6.getStopId(), "Maharashtrian");
        vendor4.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Poha", "Flattened rice with vegetables", 35.0, "VEG"));
        vendor4.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Misal Pav", "Spicy sprout curry with bread", 60.0, "VEG"));
        vendor4.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Egg Bhurji", "Scrambled eggs with spices", 70.0, "NON-VEG"));
        vendor4.addMenuItem(new FoodItem(IdGenerator.nextItemId(), "Cold Coffee", "Chilled coffee with milk", 55.0, "BEVERAGE"));
        addVendor(vendor4);
        stop6.addVendor(vendor4.getVendorId());
        updateStop(stop6);

        save();
    }
}
