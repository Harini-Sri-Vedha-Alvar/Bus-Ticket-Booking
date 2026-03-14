package com.ticketsystem.service;

import com.ticketsystem.data.DataStore;
import com.ticketsystem.model.*;
import com.ticketsystem.util.IdGenerator;

import java.util.Collection;
import java.util.List;

public class BookingService {
    private final DataStore dataStore;

    public BookingService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public Booking bookTicket(String userId, String routeId, int seatNumber, String travelDate) {
        Route route = dataStore.getRouteById(routeId);
        if (route == null) return null;

        Bus bus = dataStore.getBusById(route.getBusId());
        if (bus == null || bus.getAvailableSeats() <= 0) return null;

        // Check if seat is already booked
        List<Booking> routeBookings = getBookingsByRoute(routeId, travelDate);
        for (Booking b : routeBookings) {
            if (b.getSeatNumber() == seatNumber && b.getStatus().equals("CONFIRMED")) {
                return null; // seat taken
            }
        }

        Booking booking = new Booking(IdGenerator.nextBookingId(), userId, routeId,
                route.getBusId(), seatNumber, travelDate, route.getBasePrice());
        bus.bookSeat();
        dataStore.updateBus(bus);
        dataStore.addBooking(booking);

        User user = dataStore.getUserById(userId);
        if (user != null) {
            user.addBookingId(booking.getBookingId());
            dataStore.addUser(user);
        }
        return booking;
    }

    public boolean cancelBooking(String bookingId, String userId) {
        Booking booking = dataStore.getBookingById(bookingId);
        if (booking == null) return false;
        if (!booking.getUserId().equals(userId) && !isAdmin(userId)) return false;
        if (booking.getStatus().equals("CANCELLED")) return false;

        booking.setStatus("CANCELLED");
        dataStore.updateBooking(booking);

        Bus bus = dataStore.getBusById(booking.getBusId());
        if (bus != null) {
            bus.cancelSeat();
            dataStore.updateBus(bus);
        }
        return true;
    }

    public FoodOrder orderFood(String bookingId, String vendorId, String stopId,
                               List<FoodOrder.OrderItem> items) {
        Booking booking = dataStore.getBookingById(bookingId);
        if (booking == null || booking.getStatus().equals("CANCELLED")) return null;

        FoodVendor vendor = dataStore.getVendorById(vendorId);
        if (vendor == null || !vendor.isOpen()) return null;

        FoodOrder order = new FoodOrder(IdGenerator.nextOrderId(), bookingId, vendorId, stopId);
        for (FoodOrder.OrderItem item : items) {
            order.addItem(item);
        }

        booking.addFoodOrder(order);
        dataStore.updateBooking(booking);
        return order;
    }

    public List<Booking> getUserBookings(String userId) {
        return dataStore.getBookingsByUser(userId);
    }

    public Collection<Booking> getAllBookings() {
        return dataStore.getAllBookings();
    }

    public Booking getBookingById(String id) {
        return dataStore.getBookingById(id);
    }

    private List<Booking> getBookingsByRoute(String routeId, String travelDate) {
        return dataStore.getAllBookings().stream()
                .filter(b -> b.getRouteId().equals(routeId) && b.getTravelDate().equals(travelDate))
                .collect(java.util.stream.Collectors.toList());
    }

    private boolean isAdmin(String userId) {
        User user = dataStore.getUserById(userId);
        return user != null && user.getRole().equals("ADMIN");
    }

    public int[] getBookedSeats(String routeId, String travelDate) {
        return getBookingsByRoute(routeId, travelDate).stream()
                .filter(b -> b.getStatus().equals("CONFIRMED"))
                .mapToInt(Booking::getSeatNumber)
                .toArray();
    }
}
