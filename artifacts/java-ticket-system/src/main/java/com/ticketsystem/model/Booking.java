package com.ticketsystem.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bookingId;
    private String userId;
    private String routeId;
    private String busId;
    private int seatNumber;
    private String travelDate;
    private double ticketPrice;
    private String status; // CONFIRMED, CANCELLED
    private String bookingTime;
    private List<FoodOrder> foodOrders;

    public Booking(String bookingId, String userId, String routeId, String busId,
                   int seatNumber, String travelDate, double ticketPrice) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.routeId = routeId;
        this.busId = busId;
        this.seatNumber = seatNumber;
        this.travelDate = travelDate;
        this.ticketPrice = ticketPrice;
        this.status = "CONFIRMED";
        this.bookingTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        this.foodOrders = new ArrayList<>();
    }

    public String getBookingId() { return bookingId; }
    public String getUserId() { return userId; }
    public String getRouteId() { return routeId; }
    public String getBusId() { return busId; }
    public int getSeatNumber() { return seatNumber; }
    public String getTravelDate() { return travelDate; }
    public double getTicketPrice() { return ticketPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getBookingTime() { return bookingTime; }
    public List<FoodOrder> getFoodOrders() { return foodOrders; }
    public void addFoodOrder(FoodOrder order) { this.foodOrders.add(order); }

    public double getTotalFoodCost() {
        return foodOrders.stream().mapToDouble(FoodOrder::getTotalCost).sum();
    }

    public double getGrandTotal() {
        return ticketPrice + getTotalFoodCost();
    }

    @Override
    public String toString() {
        return String.format("Booking[id=%s, user=%s, route=%s, seat=%d, date=%s, status=%s, price=Rs.%.2f]",
                bookingId, userId, routeId, seatNumber, travelDate, status, ticketPrice);
    }
}
