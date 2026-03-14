package com.ticketsystem.service;

import com.ticketsystem.db.DatabaseManager;
import com.ticketsystem.model.Booking;
import com.ticketsystem.model.FoodOrder;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BookingService {

    private final DatabaseManager db;

    public BookingService(DatabaseManager db) {
        this.db = db;
    }

    public Booking bookTicket(String userId, String routeId, String busId,
                              int seatNumber, String travelDate, double price) {
        // Check seat availability
        if (isSeatTaken(routeId, seatNumber, travelDate)) return null;

        String id = db.nextId("booking", "BK");
        String bookingTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        String sql = "INSERT INTO bookings VALUES (?,?,?,?,?,?,?,'CONFIRMED',?)";

        try (Connection conn = db.getConnection()) {
            // Insert booking
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, id); ps.setString(2, userId); ps.setString(3, routeId);
                ps.setString(4, busId); ps.setInt(5, seatNumber); ps.setString(6, travelDate);
                ps.setDouble(7, price); ps.setString(8, bookingTime);
                ps.executeUpdate();
            }
            // Decrement available seats
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE buses SET available_seats = available_seats - 1 WHERE bus_id=? AND available_seats > 0")) {
                ps.setString(1, busId);
                ps.executeUpdate();
            }
            return new Booking(id, userId, routeId, busId, seatNumber, travelDate, price, "CONFIRMED", bookingTime);
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public boolean cancelBooking(String bookingId, String userId, boolean isAdmin) {
        Booking b = getBookingById(bookingId);
        if (b == null || b.getStatus().equals("CANCELLED")) return false;
        if (!isAdmin && !b.getUserId().equals(userId)) return false;

        try (Connection conn = db.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE bookings SET status='CANCELLED' WHERE booking_id=?")) {
                ps.setString(1, bookingId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE buses SET available_seats = available_seats + 1 WHERE bus_id=?")) {
                ps.setString(1, b.getBusId());
                ps.executeUpdate();
            }
            return true;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public FoodOrder orderFood(String bookingId, String vendorId, String stopId,
                               List<FoodOrder.OrderItem> items) {
        String orderId = db.nextId("order", "OR");
        double total = items.stream().mapToDouble(FoodOrder.OrderItem::getSubtotal).sum();
        String insertOrder = "INSERT INTO food_orders VALUES (?,?,?,?,?,'CONFIRMED')";
        String insertItem = "INSERT INTO order_items(order_id,item_id,item_name,quantity,unit_price) VALUES (?,?,?,?,?)";

        try (Connection conn = db.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(insertOrder)) {
                ps.setString(1, orderId); ps.setString(2, bookingId); ps.setString(3, vendorId);
                ps.setString(4, stopId); ps.setDouble(5, total);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(insertItem)) {
                for (FoodOrder.OrderItem item : items) {
                    ps.setString(1, orderId); ps.setString(2, item.getItemId());
                    ps.setString(3, item.getItemName()); ps.setInt(4, item.getQuantity());
                    ps.setDouble(5, item.getUnitPrice());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            FoodOrder order = new FoodOrder(orderId, bookingId, vendorId, stopId, total, "CONFIRMED");
            items.forEach(order::addItem);
            return order;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    public Booking getBookingById(String id) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM bookings WHERE booking_id=?")) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Booking b = mapBooking(rs);
                loadFoodOrders(conn, b);
                return b;
            }
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return null;
    }

    public List<Booking> getUserBookings(String userId) {
        List<Booking> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM bookings WHERE user_id=? ORDER BY booking_id DESC")) {
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Booking b = mapBooking(rs);
                loadFoodOrders(conn, b);
                list.add(b);
            }
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return list;
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM bookings ORDER BY booking_id DESC")) {
            while (rs.next()) {
                Booking b = mapBooking(rs);
                loadFoodOrders(conn, b);
                list.add(b);
            }
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
        return list;
    }

    public int[] getBookedSeats(String routeId, String travelDate) {
        String sql = "SELECT seat_number FROM bookings WHERE route_id=? AND travel_date=? AND status='CONFIRMED'";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, routeId); ps.setString(2, travelDate);
            ResultSet rs = ps.executeQuery();
            List<Integer> seats = new ArrayList<>();
            while (rs.next()) seats.add(rs.getInt("seat_number"));
            return seats.stream().mapToInt(Integer::intValue).toArray();
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    private boolean isSeatTaken(String routeId, int seatNumber, String travelDate) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE route_id=? AND seat_number=? AND travel_date=? AND status='CONFIRMED'";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, routeId); ps.setInt(2, seatNumber); ps.setString(3, travelDate);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) { throw new RuntimeException(e.getMessage(), e); }
    }

    private void loadFoodOrders(Connection conn, Booking booking) throws SQLException {
        String sql = "SELECT * FROM food_orders WHERE booking_id=?";
        String itemSql = "SELECT * FROM order_items WHERE order_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, booking.getBookingId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                FoodOrder order = new FoodOrder(rs.getString("order_id"), rs.getString("booking_id"),
                        rs.getString("vendor_id"), rs.getString("stop_id"),
                        rs.getDouble("total_cost"), rs.getString("status"));
                try (PreparedStatement psI = conn.prepareStatement(itemSql)) {
                    psI.setString(1, order.getOrderId());
                    ResultSet rsI = psI.executeQuery();
                    while (rsI.next()) {
                        order.getItems().add(new FoodOrder.OrderItem(
                                rsI.getString("item_id"), rsI.getString("item_name"),
                                rsI.getInt("quantity"), rsI.getDouble("unit_price")));
                    }
                }
                booking.addFoodOrder(order);
            }
        }
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        return new Booking(rs.getString("booking_id"), rs.getString("user_id"),
                rs.getString("route_id"), rs.getString("bus_id"),
                rs.getInt("seat_number"), rs.getString("travel_date"),
                rs.getDouble("ticket_price"), rs.getString("status"),
                rs.getString("booking_time"));
    }
}
